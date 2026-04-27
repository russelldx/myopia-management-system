package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户分页查询VO
 *
 */
@Data
@Schema(description = "用户分页查询VO")
public class UserPageVO {

    @Schema(description = "用户ID")
    private String id;

    @Schema(description = "用户姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "身份类型")
    private String userType;

    @Schema(description = "性别")
    private String gender;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}