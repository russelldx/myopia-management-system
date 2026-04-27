package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.common.ResultCode;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.GiftMapper;
import com.swpu.myopia_management.mapper.InstitutionMapper;
import com.swpu.myopia_management.mapper.ParentGiftMapper;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.mapper.PatientResearchGroupMapper;
import com.swpu.myopia_management.mapper.StudentMapper;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.Student;
import com.swpu.myopia_management.model.dto.AddServiceTypeDTO;
import com.swpu.myopia_management.model.dto.UpdateServiceTypeDTO;
import com.swpu.myopia_management.model.entity.Gift;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.ResearchGroup;
import com.swpu.myopia_management.model.vo.AreaPatientWithGroupVO;
import com.swpu.myopia_management.model.vo.PatientResearchGroupsVO;
import com.swpu.myopia_management.model.vo.PatientServiceTypeVO;
import com.swpu.myopia_management.model.vo.ServiceTypeVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.ParentGiftPrefix;
import com.swpu.myopia_management.redis.key.ServiceTypePrefix;
import com.swpu.myopia_management.service.GiftService;
import com.swpu.myopia_management.util.JsonFileUtil;
import com.swpu.myopia_management.util.RegionUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 公益礼包表服务实现类
 */
@Service
public class GiftServiceImpl extends ServiceImpl<GiftMapper, Gift> implements GiftService {
    private static final String FILE_NAME = "research_groups";
    private static final String CACHE_KEY_ALL = "list";

    @Resource
    private JsonFileUtil jsonFileUtil;

    @Resource
    private RedisService redisService;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private com.swpu.myopia_management.service.PatientResearchGroupService patientResearchGroupService;

    @Resource
    private PatientResearchGroupMapper patientResearchGroupMapper;


    @Resource
    private ParentGiftMapper parentGiftMapper;

    @Resource
    private InstitutionMapper institutionMapper;

    @Resource
    private StudentMapper studentMapper;

    /**
     * 添加公益礼包
     *
     * @param dto 添加公益礼包的DTO对象
     * @return 添加的公益礼包的id
     */
    @Override
    public Long addGift(AddServiceTypeDTO dto) {
        // 查询是否有相应的分组
        ResearchGroup existingGroup = jsonFileUtil.getById(FILE_NAME, dto.getGiftGroupId(), ResearchGroup.class);
        if (existingGroup == null) {
            throw new BusinessException("研究分组不存在");
        }
        Gift gift = new Gift();
        BeanUtil.copyProperties(dto, gift);
        gift.setServiceName(getServiceName(dto.getGiftGroupId()));
        this.save(gift);
        // 清理缓存
        clearCache();
        return gift.getId();
    }

    /**
     * 分页查询服务类型列表
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param groupId   分组ID(可选,为null时查询全部)
     * @return 服务类型分页列表
     */
    @Override
    public Page<ServiceTypeVO> pageServiceTypes(Integer pageNum, Integer pageSize, String groupId) {
        // 构建缓存key
        String cacheKey;
        ServiceTypePrefix cachePrefix;
            
        if (StrUtil.isNotBlank(groupId)) {
            // 按分组查询
            cachePrefix = ServiceTypePrefix.SERVICE_TYPE_PAGE_GROUP;
            cacheKey = groupId + ":" + pageNum + ":" + pageSize;
        } else {
            // 查询全部
            cachePrefix = ServiceTypePrefix.SERVICE_TYPE_PAGE_ALL;
            cacheKey = pageNum + ":" + pageSize;
        }
            
        // 尝试从缓存获取
        Page<ServiceTypeVO> cachedPage = redisService.get(cachePrefix, cacheKey, Page.class);
        if (cachedPage != null) {
            return cachedPage;
        }
            
        // 缓存不存在,从数据库查询
        // 创建分页对象
        Page<Gift> giftPage = new Page<>(pageNum, pageSize);
            
        // 构建查询条件
        LambdaQueryWrapper<Gift> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(groupId)) {
            queryWrapper.eq(Gift::getGroupId, groupId);
        }
        // 按创建时间降序排列
        queryWrapper.orderByDesc(Gift::getCreatedAt);
            
        // 执行分页查询
        Page<Gift> resultPage = this.page(giftPage, queryWrapper);
            
        // 转换为 VO
        Page<ServiceTypeVO> voPage = new Page<>();
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());
        voPage.setTotal(resultPage.getTotal());
        voPage.setRecords(buildServiceTypeVOList(resultPage.getRecords()));
            
        // 写入缓存
        redisService.set(cachePrefix, cacheKey, voPage);
            
        return voPage;
    }

    /**
     * 根据ID获取公益礼包详情
     * @param id 公益礼包ID
     * @return 公益礼包详情，如果不存在则返回null
     */
    @Override
    public ServiceTypeVO getServiceTypeById(Long id) {
        // 先从缓存获取
        ServiceTypeVO cachedVO = redisService.get(ServiceTypePrefix.SERVICE_TYPE_BY_ID, String.valueOf(id), ServiceTypeVO.class);
        if (cachedVO != null) {
            return cachedVO;
        }
        // 缓存不存在，从数据库查询
        Gift gift = this.getById(id);
        if (gift == null) {
            return null;
        }
        ServiceTypeVO vo = buildServiceTypeVO(gift);
        // 写入缓存
        redisService.set(ServiceTypePrefix.SERVICE_TYPE_BY_ID, String.valueOf(id), vo);
        return vo;
    }

    /**
     * 修改公益礼包
     * @param dto 修改服务类型DTO
     */
    @Override
    public void updateServiceType(UpdateServiceTypeDTO dto) {
        Gift gift = this.getById(dto.getId());
        if (gift == null) {
            throw new BusinessException("服务类型不存在");
        }
        // 更新字段
        if (dto.getGiftName() != null) {
            gift.setGiftName(dto.getGiftName());
        }
        if (dto.getContent() != null) {
            gift.setContent(dto.getContent());
        }
        if (dto.getTargetAudience() != null) {
            gift.setTargetAudience(dto.getTargetAudience());
        }
        if (dto.getValue() != null) {
            gift.setValue(dto.getValue());
        }
        this.updateById(gift);
        // 清理缓存
        clearCache();
        redisService.delete(ServiceTypePrefix.SERVICE_TYPE_BY_ID, String.valueOf(dto.getId()));
    }

    /**
     * 修改公益礼包状态
     * @param id 公益礼包ID
     * @param status 状态
     */
    @Override
    public void updateStatus(Long id, Integer status) {
        Gift gift = this.getById(id);
        if (gift == null) {
            throw new BusinessException("服务类型不存在");
        }
        gift.setStatus(status);
        this.updateById(gift);
        // 清理缓存
        clearCache();
        redisService.delete(ServiceTypePrefix.SERVICE_TYPE_BY_ID, String.valueOf(id));
    }

    /**
     * 删除公益礼包
     * @param id 公益礼包ID
     */
    @Override
    public void deleteServiceType(Long id) {
        Gift gift = this.getById(id);
        if (gift == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "服务类型不存在");
        }
        this.removeById(id);
        // 清理缓存
        clearCache();
        redisService.delete(ServiceTypePrefix.SERVICE_TYPE_BY_ID, String.valueOf(id));
    }

    /**
     * 批量删除
     * @param ids 服务类型ID集合
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteServiceTypes(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 批量删除
        this.removeByIds(ids);
        // 清理缓存
        clearCache();
        // 清理各个ID的缓存
        for (Long id : ids) {
            redisService.delete(ServiceTypePrefix.SERVICE_TYPE_BY_ID, String.valueOf(id));
        }
    }


    /**
     * 根据患者ID获取服务类型列表（医生/区域管理端使用，包含是否已发放标记）
     * @param patientId 患者ID
     * @return 服务类型列表（含是否已发放标记）
     */
    @Override
    public List<PatientServiceTypeVO> getPatientServiceTypes(String patientId) {
        // 通过关联表查询患者的研究分组ID列表
       PatientResearchGroupsVO groupsVO =
            patientResearchGroupService.getPatientResearchGroups(patientId);

        if (groupsVO == null || groupsVO.getResearchGroupIds() == null || groupsVO.getResearchGroupIds().isEmpty()) {
            throw new BusinessException("请先给患者分配组别");
        }

        List<String> groupId = groupsVO.getResearchGroupIds();

        // 查询该患者已发放的礼包ID
        List<Long> grantedGiftIds = parentGiftMapper.selectList(
                new LambdaQueryWrapper<com.swpu.myopia_management.model.entity.ParentGift>()
                        .eq(com.swpu.myopia_management.model.entity.ParentGift::getPatientId, patientId)
                        .select(com.swpu.myopia_management.model.entity.ParentGift::getGiftId)
        ).stream().map(com.swpu.myopia_management.model.entity.ParentGift::getGiftId).toList();

        List<Gift> gifts = this.list(new LambdaQueryWrapper<Gift>()
                .in(Gift::getGroupId, groupId)
                .eq(Gift::getStatus, 1));

        return gifts.stream().map(gift -> {
            PatientServiceTypeVO vo = new PatientServiceTypeVO();
            BeanUtil.copyProperties(gift, vo);
            vo.setGranted(grantedGiftIds.contains(gift.getId()));
            return vo;
        }).toList();
    }

    /**
     * 根据组名获取服务名称
     * 如 干预组 -> 干预礼包
     */
    private String getServiceName(String groupName) {
        return groupName.substring(0, groupName.length() - 1) + "礼包";
    }

    /**
     * 构建ServiceTypeVO列表
     */
    private List<ServiceTypeVO> buildServiceTypeVOList(List<Gift> gifts) {
        return BeanUtil.copyToList(gifts, ServiceTypeVO.class);
    }

    /**
     * 构建单个ServiceTypeVO
     */
    private ServiceTypeVO buildServiceTypeVO(Gift gift) {
        ServiceTypeVO serviceTypeVO = new ServiceTypeVO();
        BeanUtil.copyProperties(gift, serviceTypeVO);
        return serviceTypeVO;
    }
    /**
     * 管理员按区域分页查询患者列表
     */
    @Override
    public IPage<AreaPatientWithGroupVO> getPatientListByArea(String areaCode, int pageNum, int pageSize) {
        // 缓存key: areaCode:pageNum:pageSize
        String cacheKey = (areaCode != null ? areaCode : "all") + ":" + pageNum + ":" + pageSize;
        IPage<AreaPatientWithGroupVO> cached = redisService.get(ParentGiftPrefix.AREA_PATIENT_LIST, cacheKey, IPage.class);
        if (cached != null) {
            return cached;
        }

        // 1. 获取区域内的患者ID列表
        List<String> patientIds = getPatientIdsByAreaCode(areaCode);
        if (patientIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        // 2. 过滤出已分组的患者（patient_research_group表中有记录的患者）
        List<String> groupedPatientIds = patientResearchGroupMapper.selectAllGroupedPatientIds();
        patientIds = patientIds.stream()
                .filter(groupedPatientIds::contains)
                .toList();
        if (patientIds.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        Page<Patient> patientPage = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Patient> query = new LambdaQueryWrapper<Patient>()
                .in(Patient::getId, patientIds)
                .orderByDesc(Patient::getCreatedAt);
        Page<Patient> resultPage = patientMapper.selectPage(patientPage, query);

        Map<String, List<String>> patientGroupMap = patientResearchGroupService.batchGetResearchGroupIds(
                resultPage.getRecords().stream().map(Patient::getId).toList());
        List<ResearchGroup> allGroups = jsonFileUtil.getAll(FILE_NAME, ResearchGroup.class);
        Map<String, String> groupNameMap = allGroups.stream()
                .collect(Collectors.toMap(ResearchGroup::getId, ResearchGroup::getName));
        Map<String, String> schoolNameMap = getSchoolNameMap(resultPage.getRecords());

        IPage<AreaPatientWithGroupVO> result = resultPage.convert(patient -> {
            AreaPatientWithGroupVO vo = new AreaPatientWithGroupVO();
            vo.setId(patient.getId());
            vo.setName(patient.getName());
            vo.setGender(patient.getGender());
            vo.setBirthDate(patient.getBirthDate() != null ? patient.getBirthDate().toString() : null);
            vo.setSchoolName(schoolNameMap.get(patient.getSchoolId()));
            List<String> groupIds = patientGroupMap.getOrDefault(patient.getId(), List.of());
            vo.setResearchGroupIds(groupIds);
            vo.setResearchGroupNames(groupIds.stream().map(groupNameMap::get).filter(Objects::nonNull).toList());
            return vo;
        });

        redisService.set(ParentGiftPrefix.AREA_PATIENT_LIST, cacheKey, result);
        return result;
    }

    /**
     * 根据区域代码获取患者ID列表
     */
    private List<String> getPatientIdsByAreaCode(String areaCode) {
        if (areaCode == null || areaCode.trim().isEmpty()) {
            return patientMapper.selectList(null).stream().map(Patient::getId).toList();
        }
        String[] names = RegionUtil.getProvinceAndCityNames(areaCode);
        String provinceName = names[0];
        String cityName = names[1];

        LambdaQueryWrapper<Institution> instQuery = new LambdaQueryWrapper<>();
        instQuery.select(Institution::getId);
        instQuery.eq(Institution::getType, "学校");
        if (cityName != null) {
            instQuery.eq(Institution::getCity, cityName);
        } else if (provinceName != null) {
            instQuery.eq(Institution::getProvince, provinceName);
        }
        List<String> schoolIds = institutionMapper.selectList(instQuery).stream().map(Institution::getId).toList();
        if (schoolIds.isEmpty()) {
            return List.of();
        }

        List<String> studentIds = studentMapper.selectList(
                new LambdaQueryWrapper<Student>()
                        .in(Student::getSchoolId, schoolIds)
                        .select(Student::getId)
        ).stream().map(Student::getId).toList();
        if (studentIds.isEmpty()) {
            return List.of();
        }

        return patientMapper.selectList(
                new LambdaQueryWrapper<Patient>()
                        .in(Patient::getStudentId, studentIds)
                        .select(Patient::getId)
        ).stream().map(Patient::getId).toList();
    }

    private Map<String, String> getSchoolNameMap(List<Patient> patients) {
        List<String> schoolIds = patients.stream()
                .map(Patient::getSchoolId).filter(Objects::nonNull).distinct().toList();
        if (schoolIds.isEmpty()) {
            return Map.of();
        }
        return institutionMapper.selectBatchIds(schoolIds).stream()
                .collect(Collectors.toMap(Institution::getId, Institution::getName, (a, b) -> a));
    }

    /**
     * 清理所有服务类型相关缓存
     */
    private void clearCache() {
        redisService.delete(ServiceTypePrefix.ALL_SERVICE_TYPES, CACHE_KEY_ALL);
        redisService.deleteByPattern(ServiceTypePrefix.SERVICE_TYPE_BY_GROUP);
    }
}
