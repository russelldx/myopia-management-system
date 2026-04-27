package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.SourceTypeEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.*;
import com.swpu.myopia_management.model.dto.PatientQueryCommonDTO;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.*;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.PatientLastCheckupPrefix;
import com.swpu.myopia_management.redis.key.PatientPagePrefix;
import com.swpu.myopia_management.redis.key.VoucherPrefix;
import com.swpu.myopia_management.service.HospitalInfoService;
import com.swpu.myopia_management.service.ParentGiftService;
import com.swpu.myopia_management.service.PatientService;
import com.swpu.myopia_management.model.dto.PatientListQueryDTO;
import com.swpu.myopia_management.util.JsonFileUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@Slf4j
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements PatientService {

    @Resource
    private InstitutionMapper institutionMapper;

    @Resource
    private AppointmentScheduleMapper appointmentScheduleMapper;

    @Resource
    private IdentifierGenerator identifierGenerator;

    @Resource
    private HospitalInfoService hospitalInfoService;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private ParentMapper parentMapper;

    @Resource
    private JsonFileUtil jsonFileUtil;

    private static final String FILE_NAME = "research_groups";

    @Resource
    private GiftMapper giftMapper;

    @Resource
    private RedisService redisService;

    @Resource
    private VoucherMapper voucherMapper;

    @Resource
    private com.swpu.myopia_management.mapper.VisionArchiveMapper visionArchiveMapper;

    @Resource
    private ParentGiftMapper parentGiftMapper;

    @Resource
    private ParentGiftService parentGiftService;

    @Resource
    private com.swpu.myopia_management.service.PatientResearchGroupService patientResearchGroupService;

    @Override
    public Page<PatientSimpleVO> getAdmittedPatients(PatientListQueryDTO queryDTO) {
        // 生成缓存 Key（基于查询条件的 JSON）
        String cacheKey = JSONUtil.toJsonStr(queryDTO);
        
        // 先尝试从缓存获取
        Page<PatientSimpleVO> cachedResult = redisService.get(PatientPagePrefix.PATIENT_PAGE, cacheKey, Page.class);
        if (cachedResult != null) {
            log.info("从缓存中获取已接诊患者分页数据：{}", cacheKey);
            return cachedResult;
        }
        
        log.info("从数据库中查询已接诊患者分页数据：{}", cacheKey);
        // 构建查询条件
        Page<PatientSimpleVO> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        // 查询已接诊的患者（通过预约记录表，status=2表示已就诊）
        List<String> patientIds = this.baseMapper.getAdmittedPatientIds(queryDTO);
        
        if (patientIds.isEmpty()) {
            return page.setRecords(List.of());
        }
        
        // 根据患者ID列表查询患者信息并转换为VO
        Page<Patient> patientPage = this.baseMapper.selectByIdsPage(new Page<>(queryDTO.getCurrent(), queryDTO.getSize()), patientIds);
        
        // 手动转换为VO对象
        List<PatientSimpleVO> voList = patientPage.getRecords().stream()
                .map(this::convertToSimpleVO)
                .collect(java.util.stream.Collectors.toList());
        
        Page<PatientSimpleVO> resultPage = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        resultPage.setRecords(voList);
        resultPage.setTotal(patientPage.getTotal());
        
        // 存入缓存
        redisService.set(PatientPagePrefix.PATIENT_PAGE, cacheKey, resultPage);
        log.info("已接诊患者分页数据已存入缓存：{}", cacheKey);
        
        return resultPage;
    }

    /**
     * 查询学校列表
     * @return 学校列表
     */
    @Override
    public List<SchoolVO> getSchoolList() {
        List<Institution> list = institutionMapper.selectList(new LambdaQueryWrapper<Institution>()
                .select(Institution::getId, Institution::getName)
                .eq(Institution::getType, "学校")
                .eq(Institution::getStatus, "正常"));
        return list.stream().map(item -> new SchoolVO(item.getId(), item.getName())).toList();
    }

    /**
     * 查询患者列表
     * @param queryDTO 查询条件
     * @return 患者列表
     */
    @Override
    public Page<PatientVO> getPatientList(PatientQueryCommonDTO queryDTO) {
        // 生成缓存 Key（基于查询条件的 JSON）
        String cacheKey = JSONUtil.toJsonStr(queryDTO);
        
        // 先尝试从缓存获取
        Page<PatientVO> cachedResult = redisService.get(PatientPagePrefix.PATIENT_PAGE, cacheKey, Page.class);
        if (cachedResult != null) {
            log.info("从缓存中获取患者分页数据：{}", cacheKey);
            return cachedResult;
        }
        
        log.info("从数据库中查询患者分页数据：{}", cacheKey);
        Page<PatientVO> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        // 处理dto中就诊状态 与 数据库中定义的映射关系, 便于编写sql
        queryDTO.setVisitStatus(queryDTO.getVisitStatus() == null ? -1 : queryDTO.getVisitStatus() - 1);

        Page<PatientVO> result = patientMapper.selectPatientWithAppointmentPage(page, queryDTO);
        
        // 对患者 ID 进行去重
        java.util.LinkedHashMap<String, PatientVO> patientMap = new java.util.LinkedHashMap<>();
        for (PatientVO patientVO : result.getRecords()) {
            if (!patientMap.containsKey(patientVO.getId())) {
                patientMap.put(patientVO.getId(), patientVO);
            }
        }
        
        // 将去重后的结果设置回 page
        List<PatientVO> distinctPatients = new java.util.ArrayList<>(patientMap.values());
        result.setRecords(distinctPatients);
        result.setTotal(distinctPatients.size());
        
        result.getRecords().forEach(patientVO -> {
            if (patientVO.getInstitutionId() != null) {
                try {
                    patientVO.setInstitutionName(hospitalInfoService.getInfo(patientVO.getInstitutionId()).getName());
                } catch (Exception e) {
                    // 如果获取医院信息失败，保持原值
                }
            }
            if (patientVO.getAppointmentType() != null) {
                String typeDesc = SourceTypeEnum.getDescriptionByCode(patientVO.getAppointmentType());
                patientVO.setAppointmentTypeDesc(typeDesc);
            }
        });
        
        // 批量填充研究分组信息
        fillResearchGroups(result.getRecords());
        
        // 存入缓存
        redisService.set(PatientPagePrefix.PATIENT_PAGE, cacheKey, result);
        log.info("患者分页数据已存入缓存：{}", cacheKey);
        
        return result;
    }
    
    /**
     * 批量填充患者研究分组信息
     */
    private void fillResearchGroups(List<PatientVO> patientVOs) {
        if (patientVOs == null || patientVOs.isEmpty()) {
            return;
        }
        
        // 提取所有患者ID
        List<String> patientIds = patientVOs.stream()
                .map(PatientVO::getId)
                .collect(java.util.stream.Collectors.toList());
        
        // 批量查询研究分组ID
        java.util.Map<String, List<String>> patientGroupMap = patientResearchGroupService.batchGetResearchGroupIds(patientIds);
        
        // 获取所有研究分组配置
        List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
        java.util.Map<String, String> groupNameMap = allGroups.stream()
                .collect(java.util.stream.Collectors.toMap(ResearchGroup::getId, ResearchGroup::getName));
        
        // 填充到每个患者VO中
        for (PatientVO vo : patientVOs) {
            List<String> groupIds = patientGroupMap.getOrDefault(vo.getId(), java.util.Collections.emptyList());
            vo.setResearchGroupIds(groupIds);
            
            List<String> groupNames = groupIds.stream()
                    .map(groupNameMap::get)
                    .filter(java.util.Objects::nonNull)
                    .collect(java.util.stream.Collectors.toList());
            vo.setResearchGroupNames(groupNames);
        }
    }
    
    /**
     * 将Patient实体转换为PatientSimpleVO
     */
    private PatientSimpleVO convertToSimpleVO(Patient patient) {
        PatientSimpleVO vo = new PatientSimpleVO();
        vo.setId(patient.getId());
        vo.setName(patient.getName());
        vo.setGender(patient.getGender());
        vo.setBirthDate(patient.getBirthDate());
        vo.setIdCard(patient.getIdCard());
        vo.setSchoolId(patient.getSchoolId());
        vo.setGrade(patient.getGrade());
        vo.setClassName(patient.getClassName());
        vo.setCreatedAt(patient.getCreatedAt());
        vo.setUpdatedAt(patient.getUpdatedAt());
        return vo;
    }

    /**
     * 获取优惠券使用详情
     * @param appointmentId 预约记录ID
     * @return 优惠券使用详情
     */
    @Override
    public VoucherUsagelVO getVoucherUsageDetail(String appointmentId) {
        VoucherUsagelVO vo = redisService.get(VoucherPrefix.getVoucherByAppointmentId, appointmentId, VoucherUsagelVO.class);
        if (vo != null) {
            return vo;
        }
        vo = voucherMapper.getVoucherByAppointmentId(appointmentId);
        redisService.set(VoucherPrefix.getVoucherByAppointmentId, appointmentId, vo);
        return vo;
    }

    /**
     * 根据患者IDs批量获取最近检查日期
     * @param patientIds 患者ID列表
     * @return Map<患者ID, 最近检查日期>
     */
    @Override
    public java.util.Map<String, java.time.LocalDate> getLastCheckupDates(java.util.List<String> patientIds) {
        if (patientIds == null || patientIds.isEmpty()) {
            return new java.util.HashMap<>();
        }

        java.util.Map<String, java.time.LocalDate> result = new java.util.HashMap<>();
        java.util.List<String> uncachedPatientIds = new java.util.ArrayList<>();

        // 1. 先从缓存中获取
        for (String patientId : patientIds) {
            java.time.LocalDate cachedDate = redisService.get(
                PatientLastCheckupPrefix.PATIENT_LAST_CHECKUP,
                patientId,
                java.time.LocalDate.class
            );
            if (cachedDate != null) {
                result.put(patientId, cachedDate);
                log.debug("从缓存获取患者{}的最近检查日期: {}", patientId, cachedDate);
            } else {
                uncachedPatientIds.add(patientId);
            }
        }

        // 2. 对于未命中的，从数据库查询
        if (!uncachedPatientIds.isEmpty()) {
            log.info("从数据库查询{}个患者的最近检查日期", uncachedPatientIds.size());
            
            // 批量查询VisionArchive表
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.swpu.myopia_management.model.entity.VisionArchive> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.select(com.swpu.myopia_management.model.entity.VisionArchive::getPatientId,
                          com.swpu.myopia_management.model.entity.VisionArchive::getLastCheckupDate)
                   .in(com.swpu.myopia_management.model.entity.VisionArchive::getPatientId, uncachedPatientIds);
            
            java.util.List<com.swpu.myopia_management.model.entity.VisionArchive> archives =
                visionArchiveMapper.selectList(wrapper);
            
            // 将查询结果放入结果集和缓存
            for (com.swpu.myopia_management.model.entity.VisionArchive archive : archives) {
                if (archive.getLastCheckupDate() != null) {
                    String pid = archive.getPatientId();
                    result.put(pid, archive.getLastCheckupDate());
                    
                    // 存入缓存
                    redisService.set(PatientLastCheckupPrefix.PATIENT_LAST_CHECKUP, pid, archive.getLastCheckupDate());
                    log.debug("患者{}的最近检查日期已存入缓存: {}", pid, archive.getLastCheckupDate());
                }
            }
            
            // 对于没有档案的患者，设置null值（可选）
            for (String pid : uncachedPatientIds) {
                if (!result.containsKey(pid)) {
                    result.put(pid, null);
                }
            }
        }

        return result;
    }
}