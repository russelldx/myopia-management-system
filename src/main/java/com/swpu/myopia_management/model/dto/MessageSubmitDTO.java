package com.swpu.myopia_management.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 消息提交DTO
 */
@Data
@Schema(description = "消息提交DTO，用于管理员向所有人发送消息 以及 用户、医生向管理员发送反馈")
@AllArgsConstructor
@NoArgsConstructor
public class MessageSubmitDTO {
    @Schema(description = "省份行政区划代码，此字段仅在超级管理员发放通知时使用")
    private String province;
    
    @Schema(description = "城市行政区划代码，此字段仅在超级管理员发放通知时使用")
    private String city;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "图片URL列表, 一次最多上传10张")
    private List<String> images;

    @Schema(description = "是否同步给该区域内的医生发送消息，默认为 false", defaultValue = "false")
    private Boolean toDoctor;

    @Schema(description = "是否通过微信服务号发送通知给家长，默认为 false", defaultValue = "false")
    private Boolean sendWeChatNotification;
}
