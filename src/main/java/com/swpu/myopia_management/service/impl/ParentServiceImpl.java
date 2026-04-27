package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.swpu.myopia_management.constant.UserType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.ParentMapper;
import com.swpu.myopia_management.model.entity.Parent;
import com.swpu.myopia_management.model.vo.ParentUserVO;
import com.swpu.myopia_management.service.ParentService;
import com.swpu.myopia_management.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 家长表服务实现类
 */
@Service
@Slf4j
public class ParentServiceImpl extends ServiceImpl<ParentMapper, Parent> implements ParentService {

    @Override
    public String getUserTypeByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Parent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Parent::getPhone, phone);
        Parent parent = this.getOne(queryWrapper);
        
        if (parent != null) {
            log.debug("找到家长用户：手机号={}, 姓名={}", phone, parent.getName());
            return UserType.PARENT;
        }
        
        return null;
    }

    @Override
    public String getUserDetailIdByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Parent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Parent::getPhone, phone);
        Parent parent = this.getOne(queryWrapper);
        
        if (parent != null) {
            log.debug("获取家长详情 ID: 手机号={}, ID={}", phone, parent.getId());
            return parent.getId();
        }
        
        return null;
    }

    @Override
    public ParentUserVO getUserDetailByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<Parent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Parent::getPhone, phone);
        Parent parent = this.getOne(queryWrapper);
        ParentUserVO VO = BeanUtil.copyProperties(parent, ParentUserVO.class);
        if (parent != null&&VO != null) {
            log.debug("获取家长详情：手机号={}, 姓名={}", phone, parent.getName());
            return VO;
        }
        
        return null;
    }

    @Override
    public Parent getParentByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }

        LambdaQueryWrapper<Parent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Parent::getPhone, phone);
        Parent parent = this.getOne(queryWrapper);
        return parent;
    }
}