package com.swpu.myopia_management.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 消息枚举类
 */
@Getter
@AllArgsConstructor
public enum MessageEnum {
    // 取镜提醒
    REMIND_GET_EYEGLASS("待领取眼镜提醒", "您预约的眼镜已到，请及时领取", MessageTypeEnum.GOGGLE_REMINDER),

    // 叫号
    CALL_PATIENT("叫号提醒", "请前往诊疗室就诊", MessageTypeEnum.CALL_NUMBER_NOTICE),

    // 报告生成
    REPORT_GENERATE("报告生成提醒", "您孩子最新的视力报告已生成，请及时查看", MessageTypeEnum.REPORT_GENERATION),

    // 复查提醒
    REMIND_REVIEW("复查提醒", "距您孩子下次复查的时间已经很近了，请按时复查", MessageTypeEnum.RECHECK_REMINDER),

    // 视力预警
    VISION_WARNING("视力预警", "您的孩子初筛视力数据已达到预警值，请预约后前往医院进行检查", MessageTypeEnum.VISION_WARNING),

    // 系统提醒(待定)
    SYSTEM_NOTICE("系统通知", "", MessageTypeEnum.SYSTEM_NOTIFICATION),

    // 预约成功通知
    RESERVATION_SUCCESS("预约成功通知", "您已成功预约，请按时前往就诊", MessageTypeEnum.SYSTEM_NOTIFICATION),

    // 进组通知
    JOIN_GROUP("进组通知", "患者已成功加入研究分组，请按要求完成后续检查和治疗", MessageTypeEnum.SYSTEM_NOTIFICATION);


    private final MessageTypeEnum messageType;

    private final String title;

    private final String context;

    private final List<String> imageUrl;

    MessageEnum(String title, String context, MessageTypeEnum messageType) {
        this.title = title;
        this.messageType = messageType;
        this.context = context;
        imageUrl = null;
    }
}
