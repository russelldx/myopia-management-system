package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息 VO 基类
 */
@Data
@Schema(description = "用户信息 VO 基类")
public class BaseUserVO {

    @Schema(description = "用户详情id（与用户id不同，用户用另一个接口获取）")
    private String id;

    @Schema(description = "手机号")
    private String phone;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "性别")
    private String gender;
    
    @Schema(description = "身份证号")
    private String idCard;
    
    @Schema(description = "状态")
    private String status;
    
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;
    
    @Schema(description = "区域代码（6 位行政区划代码，管理员为空）")
    private String areaCode;
    
    @Schema(description = "省份名称（如：四川省，管理员为空）")
    private String provinceName;
    
    @Schema(description = "城市名称（如：成都市，管理员为空；若区域代码为省级则此字段为空）")
    private String cityName;
    
    @Deprecated
    @Schema(description = "区域名称（已废弃，请使用 provinceName 和 cityName）")
    private String areaName;
}
