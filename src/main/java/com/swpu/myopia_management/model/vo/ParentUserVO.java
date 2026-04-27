package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 家长用户信息 VO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "家长用户信息 VO")
public class ParentUserVO extends BaseUserVO {
    
    @Schema(description = "紧急联系人")
    private String emergencyContact;
    
    @Schema(description = "紧急联系电话")
    private String emergencyPhone;
    
    @Schema(description = "家庭地址")
    private String address;

    @Schema(description = "头像URL")
    private String avatarUrl;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "邮箱")
    private String email;

}
