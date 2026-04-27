package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * PatientVO
 * 就诊患者列表VO（非嵌套结构）
 * @author russell
 * @date 2026/2/13
 */
@Data
@Schema(description = "就诊患者列表VO")
@AllArgsConstructor
@NoArgsConstructor
public class PatientVO {
    
    // 患者基本信息
    @Schema(description = "患者ID")
    private String id;
    
    @Schema(description = "患者姓名")
    private String name;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "出生日期")
    private LocalDate birthDate;

    
    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "学校ID")
    private String schoolId;
    
    @Schema(description = "年级")
    private String grade;
    
    @Schema(description = "班级")
    private String className;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
    
    // 预约信息
    @Schema(description = "预约记录ID")
    private String appointmentId;
    
    @Schema(description = "预约日期")
    private LocalDate scheduleDate;
    
    @Schema(description = "时间段：0 8:00-9:00, 1 9:00-10:00, 2 10:00-11:30, 3 14:30-15:30, 4 15:30-16:30, 5 16:30-18:00")
    private Integer timeSlot;
    
    @Schema(description = "预约类型：1-常规检查/2-视功能训练")
    private Integer appointmentType;
    
    @Schema(description = "预约类型描述：常规检查/视功能训练")
    private String appointmentTypeDesc;
    
    @Schema(description = "是否初诊")
    private Boolean isFirstVisit;
    
    @Schema(description = "医疗机构名称")
    private String institutionName;
    
    @Schema(description = "医疗机构ID")
    private String institutionId;
    
    @Schema(description = "预约状态：0-待就诊，1-就诊中，2-已就诊")
    private Integer status;
    
    @Schema(description = "预约创建时间")
    private LocalDateTime appointmentCreatedAt;

    @Schema(description = "是否配镜：0-未配镜，1-已配镜")
    private Integer isGlasses;

    @Schema(description = "研究分组ID列表")
    private List<String> researchGroupIds;
    
    @Schema(description = "研究分组名称列表")
    private List<String> researchGroupNames;
}
