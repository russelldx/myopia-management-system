package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.entity.Parent;

/**
 * 家长表服务接口
 */
public interface ParentService extends IService<Parent>, UserInfoService{


    Parent getParentByPhone(String phone);
}