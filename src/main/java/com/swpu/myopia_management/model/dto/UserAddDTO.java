package com.swpu.myopia_management.model.dto;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 添加用户DTO
 *
 */
@Data
@Schema(description = "添加用户DTO")
public class UserAddDTO {

    @Schema(description = "用户姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户姓名不能为空")
    private String name;

    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @Schema(description = "身份类型：admin-管理员, doctor-医院管理员,parent-家长,area_admin区域管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "身份类型不能为空")
    private String userType;

    @Schema(description = "所属机构 ID（医生和管理员需要）")
    private String institutionId;
    
    @Schema(description = "所属区域代码，超级管理员可选择区域，区域管理员只能添加自己区域的用户")
    private String areaCode;

    @Schema(description = "管理区域代码（超级管理员为空，区域管理员填写区域编码）")
    private String ManagerAreaCode;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "身份证号")
    private String idCard;


}