package com.swpu.myopia_management.service;

import com.swpu.myopia_management.model.vo.BaseUserVO;

/**
 * 用户信息服务接口
 * 定义通用的用户信息查询方法
 */
public interface UserInfoService {
    
    /**
     * 通过手机号查询用户类型
     * @param phone 手机号
     * @return 用户类型，如果不存在返回null
     */
    String getUserTypeByPhone(String phone);
    
    /**
     * 通过手机号查询用户详细信息ID
     * @param phone 手机号
     * @return 用户详细信息ID，如果不存在返回null
     */
    String getUserDetailIdByPhone(String phone);
    
    /**
     * 通过手机号查询用户详细信息
     * @param phone 手机号
     * @return 用户详细信息对象，如果不存在返回null
     */
   BaseUserVO getUserDetailByPhone(String phone);
}