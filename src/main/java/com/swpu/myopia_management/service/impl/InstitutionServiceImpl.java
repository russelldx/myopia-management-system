package com.swpu.myopia_management.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.AppointmentScheduleMapper;
import com.swpu.myopia_management.mapper.DoctorMapper;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.mapper.VoucherMapper;
import com.swpu.myopia_management.mapper.InstitutionMapper;
import com.swpu.myopia_management.model.dto.InstitutionDTO;
import com.swpu.myopia_management.model.dto.InstitutionPageQueryDTO;
import com.swpu.myopia_management.model.entity.AppointmentSchedule;
import com.swpu.myopia_management.model.entity.Doctor;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.SchoolHospitalRelation;
import com.swpu.myopia_management.model.entity.Voucher;
import com.swpu.myopia_management.model.vo.InstitutionPageVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.InstitutionPagePrefix;
import com.swpu.myopia_management.redis.key.InstitutionPrefix;
import com.swpu.myopia_management.service.InstitutionService;
import com.swpu.myopia_management.service.SchoolHospitalRelationService;
import com.swpu.myopia_management.util.RegionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.hutool.core.bean.BeanUtil.copyProperties;

/**
 * 机构表服务实现类
 */
@Service
@Slf4j
public class InstitutionServiceImpl extends ServiceImpl<InstitutionMapper, Institution> implements InstitutionService {

    private final SchoolHospitalRelationService schoolHospitalRelationService;
    
    private final RedisService redisService;
    
    private final DoctorMapper doctorMapper;
    
    private final PatientMapper patientMapper;
    
    private final AppointmentScheduleMapper appointmentScheduleMapper;
    
    @SuppressWarnings("deprecation")
    private final VoucherMapper voucherMapper;

    public InstitutionServiceImpl(
            SchoolHospitalRelationService schoolHospitalRelationService, 
            RedisService redisService,
            DoctorMapper doctorMapper,
            PatientMapper patientMapper,
            AppointmentScheduleMapper appointmentScheduleMapper,
            VoucherMapper voucherMapper) {
        this.schoolHospitalRelationService = schoolHospitalRelationService;
        this.redisService = redisService;
        this.doctorMapper = doctorMapper;
        this.patientMapper = patientMapper;
        this.appointmentScheduleMapper = appointmentScheduleMapper;
        this.voucherMapper = voucherMapper;
    }

    @Override
    public IPage<InstitutionPageVO> getInstitutionPage(InstitutionPageQueryDTO queryDTO) {
        // 生成缓存 Key（基于查询条件的 JSON）
        String cacheKey = JSONUtil.toJsonStr(queryDTO);
        
        // 先尝试从缓存获取
        IPage<InstitutionPageVO> cachedResult = redisService.get(InstitutionPagePrefix.INSTITUTION_PAGE, cacheKey, IPage.class);
        if (cachedResult != null) {
            log.info("从缓存中获取机构分页数据：{}", cacheKey);
            return cachedResult;
        }
        
        log.info("从数据库中查询机构分页数据：{}", cacheKey);
        // 构建分页对象
        Page<Institution> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 构建查询条件
        LambdaQueryWrapper<Institution> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按名称模糊查询
        if (queryDTO.getName() != null && !queryDTO.getName().trim().isEmpty()) {
            queryWrapper.like(Institution::getName, queryDTO.getName());
        }
        
        // 按类型查询
        if (queryDTO.getType() != null && !queryDTO.getType().trim().isEmpty()) {
            queryWrapper.eq(Institution::getType, queryDTO.getType());
        }
        
        // 按省份查询
        if (queryDTO.getProvince() != null && !queryDTO.getProvince().trim().isEmpty()) {
            queryWrapper.eq(Institution::getProvince, queryDTO.getProvince());
        }
        
        // 按城市查询
        if (queryDTO.getCity() != null && !queryDTO.getCity().trim().isEmpty()) {
            queryWrapper.eq(Institution::getCity, queryDTO.getCity());
        }
        
        // 按状态查询
        if (queryDTO.getStatus() != null && !queryDTO.getStatus().trim().isEmpty()) {
            queryWrapper.eq(Institution::getStatus, queryDTO.getStatus());
        }
        
        // 按区域代码查询（超级管理员可选填，区域管理员自动填充）
        if (queryDTO.getAreaCode() != null && !queryDTO.getAreaCode().trim().isEmpty()) {
            // 通过区域代码获取城市名进行匹配
            RegionUtil.RegionInfo region = RegionUtil.getByCode(queryDTO.getAreaCode());
            if (region != null) {
                String cityName = region.getName();
                queryWrapper.and(wrapper -> wrapper
                    .eq(Institution::getCity, cityName)
                );
            }
        }
        
        // 按创建时间降序排列
        queryWrapper.orderByDesc(Institution::getCreatedAt);
        
        // 执行分页查询
        IPage<Institution> institutionPage = this.page(page, queryWrapper);
        
        // 转换为VO对象
        Page<InstitutionPageVO> voPage = new Page<>(institutionPage.getCurrent(), institutionPage.getSize(), institutionPage.getTotal());
        
        // 转换数据
        voPage.setRecords(institutionPage.getRecords().stream().map(institution -> {
            InstitutionPageVO vo = new InstitutionPageVO();
            copyProperties(institution, vo);
            return vo;
        }).toList());
        
        // 存入缓存
        redisService.set(InstitutionPagePrefix.INSTITUTION_PAGE, cacheKey, voPage);
        log.info("机构分页数据已存入缓存：{}", cacheKey);
        
        return voPage;
    }

    @Override
    public String addInstitution(InstitutionDTO institutionDTO) {
        // 检查机构名称是否已存在
        LambdaQueryWrapper<Institution> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Institution::getName, institutionDTO.getName());
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException("机构名称已存在");
        }

        // 创建机构实体
        Institution institution = new Institution();
        copyProperties(institutionDTO, institution);
        
        // 设置默认状态
        if (institution.getStatus() == null || institution.getStatus().trim().isEmpty()) {
            institution.setStatus("正常");
        }

        // 保存机构
        this.save(institution);
        
        // 清理机构分页缓存
        redisService.deleteByPattern(InstitutionPagePrefix.INSTITUTION_PAGE);
        redisService.deleteByPattern(InstitutionPrefix.INSTITUTION_ALL);

        //若为学校，查询其同地域内的医院并自动关联
        if ("学校".equals(institution.getType())) {
            LambdaQueryWrapper<Institution> queryWrapper2 = new LambdaQueryWrapper<>();
            queryWrapper2.eq(Institution::getType, "医院")
                       .eq(Institution::getProvince, institution.getProvince())
                       .eq(Institution::getCity, institution.getCity());
            for (Institution hospital : this.list(queryWrapper2)) {
                SchoolHospitalRelation relation = new SchoolHospitalRelation();
                relation.setSchoolId(institution.getId());
                relation.setHospitalId(hospital.getId());
                schoolHospitalRelationService.save(relation);
                log.info("关联学校与医院成功: schoolId={}, hospitalId={}", institution.getId(), hospital.getId());
            }
        }

        log.info("添加机构成功: name={}, type={}", institutionDTO.getName(), institutionDTO.getType());
        return "机构添加成功";
    }

    @Override
    public String updateInstitution(InstitutionDTO institutionDTO) {
        if (institutionDTO.getId() == null || institutionDTO.getId().trim().isEmpty()) {
            throw new BusinessException("机构ID不能为空");
        }

        // 检查机构是否存在
        Institution existingInstitution = this.getById(institutionDTO.getId());
        if (existingInstitution == null) {
            throw new BusinessException("机构不存在");
        }

        // 检查机构名称是否与其他机构重复
        if (institutionDTO.getName() != null && !institutionDTO.getName().equals(existingInstitution.getName())) {
            LambdaQueryWrapper<Institution> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Institution::getName, institutionDTO.getName())
                       .ne(Institution::getId, institutionDTO.getId());
            if (this.count(queryWrapper) > 0) {
                throw new BusinessException("机构名称已存在");
            }
        }

        // 更新机构信息
        Institution institution = new Institution();
        copyProperties(institutionDTO, institution);
        this.updateById(institution);
                
        // 清理机构分页缓存和详情缓存
        redisService.deleteByPattern(InstitutionPagePrefix.INSTITUTION_PAGE);
        redisService.deleteByPattern(InstitutionPrefix.INSTITUTION_ALL);
        redisService.delete(InstitutionPrefix.INSTITUTION_DETAIL, institutionDTO.getId());
        
        log.info("更新机构成功：id={}, name={}", institutionDTO.getId(), institutionDTO.getName());
        return "机构更新成功";
    }

    @Override
    public String deleteInstitution(String id) {
        // 检查机构是否存在
        Institution institution = this.getById(id);
        if (institution == null) {
            throw new BusinessException("机构不存在");
        }

        // 检查机构是否被引用
        checkInstitutionReferences(id, institution.getName());
        
        // 执行删除（逻辑删除）
        this.removeById(id);
                
        // 清理机构分页缓存和详情缓存
        redisService.deleteByPattern(InstitutionPagePrefix.INSTITUTION_PAGE);
        redisService.deleteByPattern(InstitutionPrefix.INSTITUTION_ALL);
        redisService.delete(InstitutionPrefix.INSTITUTION_DETAIL, id);
        
        log.info("删除机构成功：id={}, name={}", id, institution.getName());
        return "机构删除成功";
    }

    @Override
    public String batchDeleteInstitutions(java.util.List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("机构ID列表不能为空");
        }

        log.info("批量删除机构请求，数量：{}", ids.size());
        
        // 1. 批量查询所有机构
        List<Institution> institutions = this.listByIds(ids);
        if (institutions.isEmpty()) {
            return "批量删除失败，所有机构ID均不存在";
        }
        
        // 2. 找出存在的和不存在的ID
        java.util.Set<String> existingIds = institutions.stream()
                .map(Institution::getId)
                .collect(java.util.stream.Collectors.toSet());
        
        int failCount = 0;
        StringBuilder errorMsg = new StringBuilder();
        
        for (String id : ids) {
            if (!existingIds.contains(id)) {
                failCount++;
                errorMsg.append(String.format("机构ID %s 不存在；", id));
            }
        }
        
        // 3. 批量检查引用关系
        List<String> validIds = new java.util.ArrayList<>();
        for (Institution institution : institutions) {
            try {
                checkInstitutionReferences(institution.getId(), institution.getName());
                validIds.add(institution.getId());
            } catch (BusinessException e) {
                failCount++;
                errorMsg.append(String.format("机构ID %s 删除失败：%s；", institution.getId(), e.getMessage()));
                log.warn("删除机构失败：id={}, 原因：{}", institution.getId(), e.getMessage());
            }
        }
        
        // 4. 批量删除
        int successCount = 0;
        if (!validIds.isEmpty()) {
            boolean result = this.removeByIds(validIds);
            if (result) {
                successCount = validIds.size();
                log.info("批量删除机构成功，数量：{}", successCount);
            }
        }
        
        // 5. 清理缓存
        redisService.deleteByPattern(InstitutionPagePrefix.INSTITUTION_PAGE);
        redisService.deleteByPattern(InstitutionPrefix.INSTITUTION_ALL);
        for (String id : existingIds) {
            redisService.delete(InstitutionPrefix.INSTITUTION_DETAIL, id);
        }
        
        // 6. 构建返回消息
        String resultMsg;
        if (failCount == 0) {
            resultMsg = String.format("批量删除成功，共删除 %d 个机构", successCount);
        } else if (successCount == 0) {
            resultMsg = String.format("批量删除失败，共 %d 个机构删除失败。错误信息：%s", failCount, errorMsg.toString());
        } else {
            resultMsg = String.format("批量删除完成，成功 %d 个，失败 %d 个。错误信息：%s", successCount, failCount, errorMsg.toString());
        }
        
        log.info(resultMsg);
        return resultMsg;
    }

    /**
     * 检查机构是否被其他数据引用
     * @param institutionId 机构ID
     * @param institutionName 机构名称
     */
    private void checkInstitutionReferences(String institutionId, String institutionName) {
        // 1. 检查是否有医生关联到该机构
        Long doctorCount = doctorMapper.selectCount(new LambdaQueryWrapper<Doctor>()
                .eq(Doctor::getInstitutionId, institutionId));
        if (doctorCount > 0) {
            throw new BusinessException(String.format(
                    "无法删除机构 '%s'，该机构下还有 %d 名医生，请先处理医生数据",
                    institutionName, doctorCount));
        }

        // 2. 检查是否有患者(学生)关联到该机构(作为学校)
        Long patientCount = patientMapper.selectCount(new LambdaQueryWrapper<Patient>()
                .eq(Patient::getSchoolId, institutionId));
        if (patientCount > 0) {
            throw new BusinessException(String.format(
                    "无法删除机构 '%s'，该学校下还有 %d 名学生，请先处理学生数据",
                    institutionName, patientCount));
        }

        // 3. 检查是否有预约记录关联到该机构
        Long appointmentCount = appointmentScheduleMapper.selectCount(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getInstitutionId, institutionId));
        if (appointmentCount > 0) {
            throw new BusinessException(String.format(
                    "无法删除机构 '%s'，该机构下还有 %d 条预约记录，请先处理预约数据",
                    institutionName, appointmentCount));
        }

        // 4. 检查是否有优惠券关联到该机构（优惠券功能已废弃，保留校验逻辑防止脏数据）
        Long voucherCount = voucherMapper.selectCount(new LambdaQueryWrapper<Voucher>()
                .eq(Voucher::getInstitutionId, institutionId));
        if (voucherCount > 0) {
            throw new BusinessException(String.format(
                    "无法删除机构 '%s'，该机构下还有 %d 张优惠券，请先处理优惠券数据",
                    institutionName, voucherCount));
        }

        // 5. 检查是否有学校-医院关联关系
        Long relationCount = schoolHospitalRelationService.count(new LambdaQueryWrapper<SchoolHospitalRelation>()
                .eq(SchoolHospitalRelation::getSchoolId, institutionId)
                .or()
                .eq(SchoolHospitalRelation::getHospitalId, institutionId));
        if (relationCount > 0) {
            throw new BusinessException(String.format(
                    "无法删除机构 '%s'，该机构还存在 %d 条学校-医院关联关系，请先解除关联",
                    institutionName, relationCount));
        }
    }

    @Override
    public IPage<Institution> getAllInstitutionsPage(Integer pageNum, Integer pageSize, String areaCode) {
        // 生成缓存 Key
        String cacheKey = pageNum + ":" + pageSize + ":" + (areaCode != null ? areaCode : "all");
        
        // 先尝试从缓存获取
        IPage<Institution> cachedResult = redisService.get(InstitutionPrefix.INSTITUTION_ALL, cacheKey, IPage.class);
        if (cachedResult != null) {
            log.info("从缓存中获取所有机构分页数据：{}", cacheKey);
            return cachedResult;
        }
        
        log.info("从数据库中查询所有机构分页数据：{}", cacheKey);
        // 构建分页对象
        Page<Institution> page = new Page<>(pageNum, pageSize);
        
        // 构建查询条件
        LambdaQueryWrapper<Institution> queryWrapper = new LambdaQueryWrapper<>();
        
        // 根据区域代码筛选机构
        if (areaCode != null && !areaCode.trim().isEmpty()) {
            // 判断是省级还是市级代码
            if (areaCode.endsWith("0000")) {
                // 省级代码，匹配省份字段
                RegionUtil.RegionInfo province = RegionUtil.getProvince(areaCode);
                if (province != null) {
                    queryWrapper.eq(Institution::getProvince, province.getName());
                    log.info("按省份筛选机构: province={}", province.getName());
                }
            } else {
                // 市级代码，匹配城市字段
                RegionUtil.RegionInfo city = RegionUtil.getCity(areaCode);
                if (city != null) {
                    queryWrapper.eq(Institution::getCity, city.getName());
                    log.info("按城市筛选机构: city={}", city.getName());
                }
            }
        }
        
        // 执行分页查询
        IPage<Institution> result = this.page(page, queryWrapper);
        
        // 存入缓存
        redisService.set(InstitutionPrefix.INSTITUTION_ALL, cacheKey, result);
        log.info("所有机构分页数据已存入缓存：{}", cacheKey);
        
        return result;
    }
}