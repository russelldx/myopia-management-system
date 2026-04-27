package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 医生用户信息 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "医生用户信息 VO")
public class DoctorUserVO extends BaseUserVO {
    
    @Schema(description = "所属机构名")
    private String institutionName;

    @Schema(description = "所属机构 ID")
    private String institutionId;

    @Schema(description = "职称")
    private String title;
    
    @Schema(description = "专业方向")
    private String specialty;
    
    @Schema(description = "执业证书编号")
    private String licenseNumber;
    
    @Schema(description = "所属科室")
    private String department;
    
    @Schema(description = "工作年限")
    private Integer workYears;
    
    @Schema(description = "医生简介")
    private String introduction;

}
