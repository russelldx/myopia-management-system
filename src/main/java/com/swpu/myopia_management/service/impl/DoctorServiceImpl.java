package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swpu.myopia_management.constant.UserType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.DoctorMapper;
import com.swpu.myopia_management.model.entity.Doctor;
import com.swpu.myopia_management.model.vo.DoctorUserVO;
import com.swpu.myopia_management.service.DoctorService;
import com.swpu.myopia_management.service.InstitutionService;
import com.swpu.myopia_management.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 医生表服务实现类
 */
@Service
@Slf4j
public class DoctorServiceImpl extends ServiceImpl<DoctorMapper, Doctor> implements DoctorService  {

    private final InstitutionService institutionService;

    public DoctorServiceImpl(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @Override
    public String getUserTypeByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Doctor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Doctor::getPhone, phone);
        Doctor doctor = this.getOne(queryWrapper);
        
        if (doctor != null) {
            log.debug("找到医生用户：手机号={}, 姓名={}", phone, doctor.getName());
            return UserType.DOCTOR;
        }
        
        return null;
    }

    @Override
    public String getUserDetailIdByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Doctor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Doctor::getPhone, phone);
        Doctor doctor = this.getOne(queryWrapper);
        
        if (doctor != null) {
            log.debug("获取医生详情 ID: 手机号={}, ID={}", phone, doctor.getId());
            return doctor.getId();
        }
        
        return null;
    }

    @Override
    public DoctorUserVO getUserDetailByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Doctor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Doctor::getPhone, phone);
        Doctor doctor = this.getOne(queryWrapper);
        DoctorUserVO vo = BeanUtil.copyProperties(doctor, DoctorUserVO.class);
        vo.setInstitutionName(institutionService.getById(doctor.getInstitutionId()).getName());
        if (doctor != null&&vo != null) {
            log.debug("获取医生详情：手机号={}, 姓名={}", phone, doctor.getName());
            return   vo;
        }
        
        return null;
    }
}