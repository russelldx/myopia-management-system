package com.swpu.myopia_management.constant;

/**
 * 用户类型常量
 * User Type Constants
 */
public class UserType {
    
    /**
     * 家长用户
     */
    public static final String PARENT = "parent";
    
    /**
     * 医生用户
     */
    public static final String DOCTOR = "doctor";
    
    /**
     * 管理员用户
     */
    public static final String ADMIN = "admin";
    
    /**
     * 区域管理员用户（在 admin 基础上加前缀）
     */
    public static final String AREA_ADMIN = "area_admin";
    
    /**
     * 私有构造函数，防止实例化
     */
    private UserType() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * 获取角色名称（用于 Sa-Token 注解等框架层面）
     * @param userType 用户类型常量
     * @return 角色名称
     */
    public static String getRoleName(String userType) {
        return userType;
    }
}
