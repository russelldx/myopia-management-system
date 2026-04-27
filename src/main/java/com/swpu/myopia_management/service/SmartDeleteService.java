package com.swpu.myopia_management.service;

import org.springframework.transaction.annotation.Transactional;

/**
 * 智能删除服务接口
 * 支持逻辑删除与物理删除相结合的策略
 */
public interface SmartDeleteService {
    
    /**
     * 智能删除学生表数据
     * <p>先物理删除同身份证号的已删除数据，再逻辑删除当前数据</p>
     * 
     * @param idCard 身份证号
     * @param currentId 当前要删除的学生 ID
     * @return 删除结果信息
     */
    String smartDeleteStudent(String idCard, String currentId);
    
    /**
     * 智能删除家长表数据
     * <p>先物理删除同手机号的已删除数据，再逻辑删除当前数据</p>
     * 
     * @param phone 手机号
     * @param currentId 当前要删除的家长 ID
     * @return 删除结果信息
     */
    String smartDeleteParent(String phone, String currentId);
    
    /**
     * 智能删除管理员表数据
     * <p>先物理删除同手机号的已删除数据，再逻辑删除当前数据</p>
     * 
     * @param phone 手机号
     * @param currentId 当前要删除的管理员 ID
     * @return 删除结果信息
     */
    String smartDeleteAdmin(String phone, String currentId);
    
    /**
     * 智能删除医生表数据
     * <p>先物理删除同手机号的已删除数据，再逻辑删除当前数据</p>
     * 
     * @param phone 手机号
     * @param currentId 当前要删除的医生 ID
     * @return 删除结果信息
     */
    String smartDeleteDoctor(String phone, String currentId);
    
    /**
     * 智能删除用户表数据
     * <p>先物理删除同手机号和微信 OpenID 的已删除数据，再逻辑删除当前数据</p>
     * 
     * @param phone 手机号（可为 null）
     * @param wechatOpenId 微信 OpenID（可为 null）
     * @param currentId 当前要删除的用户 ID
     * @return 删除结果信息
     */
    String smartDeleteUser(String phone, String wechatOpenId, String currentId);

    @Transactional(rollbackFor = Exception.class)
    String batchSmartDeleteStudents(java.util.List<String> idCards, java.util.List<String> currentIds);

    @Transactional(rollbackFor = Exception.class)
    String batchSmartDeleteUsers(java.util.List<String> phones, java.util.List<String> wechatOpenIds, java.util.List<String> currentIds);
    
    /**
     * 批量智能删除管理员表数据
     */
    @Transactional(rollbackFor = Exception.class)
    String batchSmartDeleteAdmins(java.util.List<String> phones, java.util.List<String> currentIds);
    
    /**
     * 批量智能删除医生表数据
     */
    @Transactional(rollbackFor = Exception.class)
    String batchSmartDeleteDoctors(java.util.List<String> phones, java.util.List<String> currentIds);
    
    /**
     * 批量智能删除家长表数据
     */
    @Transactional(rollbackFor = Exception.class)
    String batchSmartDeleteParents(java.util.List<String> phones, java.util.List<String> currentIds);
}
