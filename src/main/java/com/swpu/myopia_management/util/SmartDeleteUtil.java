package com.swpu.myopia_management.util;

import com.swpu.myopia_management.service.SmartDeleteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 智能删除工具类
 * 
 * @date 2026/3/29
 */
@Component
public class SmartDeleteUtil {
    
    private static SmartDeleteService smartDeleteService;
    
    @Autowired
    public void setSmartDeleteService(SmartDeleteService smartDeleteService) {
        SmartDeleteUtil.smartDeleteService = smartDeleteService;
    }
    
    /**
     * 智能删除家长表数据（基于手机号）
     */
    public static String deleteParent(String phone, String currentId) {
        return smartDeleteService.smartDeleteParent(phone, currentId);
    }
    
    /**
     * 智能删除学生表数据（基于身份证号）
     */
    public static String deleteStudent(String idCard, String currentId) {
        return smartDeleteService.smartDeleteStudent(idCard, currentId);
    }
    
    /**
     * 智能删除管理员表数据（基于手机号）
     */
    public static String deleteAdmin(String phone, String currentId) {
        return smartDeleteService.smartDeleteAdmin(phone, currentId);
    }
    
    /**
     * 智能删除医生表数据（基于手机号）
     */
    public static String deleteDoctor(String phone, String currentId) {
        return smartDeleteService.smartDeleteDoctor(phone, currentId);
    }
    
    /**
     * 智能删除用户表数据（基于手机号和微信 OpenID）
     */
    public static String deleteUser(String phone, String wechatOpenId, String currentId) {
        return smartDeleteService.smartDeleteUser(phone, wechatOpenId, currentId);
    }
    
    /**
     * 智能删除用户表数据（简化版，自动查询手机号和微信 OpenID）
     */
    public static String deleteUserId(String userId) {
        return smartDeleteService.smartDeleteUser(null, null, userId);
    }
    
    /**
     * 批量智能删除学生
     */
    public static String batchDeleteStudents(java.util.List<String> idCards, java.util.List<String> currentIds) {
        return smartDeleteService.batchSmartDeleteStudents(idCards, currentIds);
    }
    
    /**
     * 批量智能删除用户
     */
    public static String batchDeleteUsers(java.util.List<String> phones, java.util.List<String> wechatOpenIds, java.util.List<String> currentIds) {
        return smartDeleteService.batchSmartDeleteUsers(phones, wechatOpenIds, currentIds);
    }
    
    /**
     * 批量智能删除管理员
     */
    public static String batchDeleteAdmins(java.util.List<String> phones, java.util.List<String> currentIds) {
        return smartDeleteService.batchSmartDeleteAdmins(phones, currentIds);
    }
    
    /**
     * 批量智能删除医生
     */
    public static String batchDeleteDoctors(java.util.List<String> phones, java.util.List<String> currentIds) {
        return smartDeleteService.batchSmartDeleteDoctors(phones, currentIds);
    }
    
    /**
     * 批量智能删除家长
     */
    public static String batchDeleteParents(java.util.List<String> phones, java.util.List<String> currentIds) {
        return smartDeleteService.batchSmartDeleteParents(phones, currentIds);
    }
}
