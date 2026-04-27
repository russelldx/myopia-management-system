package com.swpu.myopia_management.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息VO
 */
@Data
@Schema(description = "消息VO")
@AllArgsConstructor
@NoArgsConstructor
public class MessageVO {

    @Schema(description = "消息ID")
    private String id;

    @Schema(description = "发送者电话（系统或管理员发放，该项为空）")
    private String phone;

    @Schema(description = "消息类型:1-配镜提醒 2-叫号通知 3-报告生成 4-复查提醒 5-视力预警 6-系统通知 7-意见反馈")
    private Integer type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "图片URL列表")
    private List<String> images;

    @Schema(description = "是否已读，0未读，1已读")
    private Integer isRead;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
