package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员用户信息 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理员用户信息 VO")
public class AdminUserVO extends BaseUserVO {
    
    @Schema(description = "所属机构名字")
    private String institutionName;
    
    @Schema(description = "管理员角色")
    private String role;
    
    @Schema(description = "管理区域代码（超级管理员为空，区域管理员有区域编码），显示时显示区域名")
    private String manageAreaCode;

    @Schema(description = "管理区域名称（超级管理员为空，区域管理员有区域名称），显示时显示区域名")
    private String manageAreaName;
    

}
