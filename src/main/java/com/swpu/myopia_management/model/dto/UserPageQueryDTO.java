package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户分页查询DTO
 *
 */
@Data
@Schema(description = "用户分页查询DTO")
public class UserPageQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "用户姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "身份类型：admin-管理员, doctor医院管理员, parent-家长")
    private String userType;

    @Schema(description = "状态：正常，停用")
    private String status;
    
    @Schema(description = "区域代码（6 位行政区划代码，超级管理员可选填，区域管理员自动填充）")
    private String areaCode;
}