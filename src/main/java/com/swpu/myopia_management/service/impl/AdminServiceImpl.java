package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swpu.myopia_management.constant.UserType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.AdminMapper;
import com.swpu.myopia_management.model.entity.Admin;
import com.swpu.myopia_management.model.vo.AdminUserVO;
import com.swpu.myopia_management.service.AdminService;
import com.swpu.myopia_management.service.InstitutionService;
import com.swpu.myopia_management.service.UserInfoService;
import com.swpu.myopia_management.util.RegionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员表服务实现类
 */
@Service
@Slf4j
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService{

    private final InstitutionServiceImpl institutionServiceImpl;
    private final InstitutionService institutionService;

    public AdminServiceImpl(InstitutionServiceImpl institutionServiceImpl, InstitutionService institutionService) {
        this.institutionServiceImpl = institutionServiceImpl;
        this.institutionService = institutionService;
    }

    @Override
    public String getUserTypeByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getPhone, phone);
        Admin admin = this.getOne(queryWrapper);
        
        if (admin != null) {
            log.debug("找到管理员用户：手机号={}, 姓名={}", phone, admin.getName());
            return UserType.ADMIN;
        }
        
        return null;
    }

    @Override
    public String getUserDetailIdByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getPhone, phone);
        Admin admin = this.getOne(queryWrapper);
        
        if (admin != null) {
            log.debug("获取管理员详情 ID: 手机号={}, ID={}", phone, admin.getId());
            return admin.getId();
        }
        
        return null;
    }

    @Override
    public AdminUserVO getUserDetailByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getPhone, phone);
        Admin admin = this.getOne(queryWrapper);
        AdminUserVO vo = BeanUtil.copyProperties(admin, AdminUserVO.class);
        vo.setInstitutionName(institutionService.getById(admin.getInstitutionId()).getName());
        if(admin.getAreaCode() != null&&UserType.AREA_ADMIN.equals(admin.getRole())){
            vo.setManageAreaName(RegionUtil.getRegionName(admin.getAreaCode()));
            vo.setManageAreaCode(admin.getAreaCode());
        }
        if (admin != null&& vo != null) {
            log.debug("获取管理员详情：手机号={}, 姓名={}", phone, admin.getName());
            return vo;
        }
        
        return null;
    }
}