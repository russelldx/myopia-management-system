package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 统一用户信息更新 DTO
 * 包含 Parent、Admin、Doctor 三种用户类型的所有字段
 */
@Data
@Schema(description = "统一用户信息更新 DTO")
public class UserUpdateDTO {
    
    @Schema(description = "用户 ID")
    private String id;
    
    @Schema(description = "用户类型（parent/admin/doctor）", required = true)
    private String userType;
    
    // ==================== 公共基础信息 ====================
    
    @Schema(description = "公共基础信息")
    private BaseInfo baseInfo;
    
    // ==================== 扩展信息（按用户类型区分） ====================
    
    @Schema(description = "家长扩展信息")
    private ParentExtension parentExtension;
    
    @Schema(description = "管理员扩展信息")
    private AdminExtension adminExtension;
    
    @Schema(description = "医生扩展信息")
    private DoctorExtension doctorExtension;
    
    /**
     * 公共基础信息
     */
    @Data
    @Schema(description = "公共基础信息")
    public static class BaseInfo {
        @Schema(description = "姓名")
        private String name;
        
        @Schema(description = "手机号")
        private String phone;
        
        @Schema(description = "身份证号")
        private String idCard;
        
        @Schema(description = "性别")
        private String gender;

        
        @Schema(description = "状态")
        private String status;
        
        @Schema(description = "密码")
        private String password;

        @Schema(description = "区域编码")
        private String areaCode;
    }
    
    /**
     * 家长扩展信息
     */
    @Data
    @Schema(description = "家长扩展信息")
    public static class ParentExtension {
        @Schema(description = "出生日期")
        private LocalDate birthDate;

        @Schema(description = "邮箱")
        private String email;

        @Schema(description = "紧急联系人")
        private String emergencyContact;
        
        @Schema(description = "紧急联系电话")
        private String emergencyPhone;
        
        @Schema(description = "家庭地址")
        private String address;

    }
    
    /**
     * 管理员扩展信息
     */
    @Data
    @Schema(description = "管理员扩展信息")
    public static class AdminExtension {
        @Schema(description = "所属机构ID")
        private String institutionId;
        @Schema(description = "管理员角色")
        private String role;

        @Schema(description = "管理区域编码")
        private String ManageAreaCode;
    }
    
    /**
     * 医生扩展信息
     */
    @Data
    @Schema(description = "医生扩展信息")
    public static class DoctorExtension {
        @Schema(description = "所属机构Id")
        private String institutionId;


        @Schema(description = "职称")
        private String title;
        
        @Schema(description = "专业方向")
        private String specialty;
        
        @Schema(description = "执业证书编号")
        private String licenseNumber;
        
        @Schema(description = "工作年限")
        private Integer workYears;
        
        @Schema(description = "医生简介")
        private String introduction;
        
        @Schema(description = "所属部门")
        private String department;
    }
}
