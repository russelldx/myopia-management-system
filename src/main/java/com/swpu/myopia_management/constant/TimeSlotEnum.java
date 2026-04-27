package com.swpu.myopia_management.constant;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * TimeSlotEnum
 * 时间段常量类, 定义各个预约时间段
 * 半个小时为一个时间段
 * 0: 07:30 - 08:00
 * 1: 08:00 - 08:30
 * 2: 08:30 - 09:00
 * 3: 09:00 - 09:30
 * 4: 09:30 - 10:00
 * 5: 10:00 - 10:30
 * 6: 10:30 - 11:00
 * 7: 11:00 - 11:30
 * 8: 11:30 - 12:00
 * 9: 14:00 - 14:30
 * 10: 14:30 - 15:00
 * 11: 15:00 - 15:30
 * 12: 15:30 - 16:00
 * 13: 16:00 - 16:30
 * 14: 16:30 - 17:00
 * 15: 17:00 - 17:30
 * 16: 17:30 - 18:00
 * 17: 18:00 - 18:30
 * 18: 18:30 - 19:00
 * @author russell
 * @date 2026/1/28
 */
@Getter
@AllArgsConstructor
public enum TimeSlotEnum {
    AM_730_8(0, "07:30", "08:00"),
    AM_8_830(1, "08:00", "08:30"),
    AM_830_9(2, "08:30", "09:00"),
    AM_9_930(3, "09:00", "09:30"),
    AM_930_10(4, "09:30", "10:00"),
    AM_10_1030(5, "10:00", "10:30"),
    AM_1030_1100(6, "10:30", "11:00"),
    AM_1100_1130(7, "11:00", "11:30"),
    AM_1130_1200(8, "11:30", "12:00"),
    AM_1400_1430(9, "14:00", "14:30"),
    PM_1430_1500(10, "14:30", "15:00"),
    PM_1500_1530(11, "15:00", "15:30"),
    PM_1530_1600(12, "15:30", "16:00"),
    PM_1600_1630(13, "16:00", "16:30"),
    PM_1630_1700(14, "16:30", "17:00"),
    PM_1700_1730(15, "17:00", "17:30"),
    PM_1730_1800(16, "17:30", "18:00"),
    PM_1800_1830(17, "18:00", "18:30"),
    PM_1830_1900(18, "18:30", "19:00");

    

    @JsonValue
    private final Integer code;

    private final String startTime;

    private final String endTime;

    /**
     * 根据代码获取枚举
     * 
     * @param code 时间段代码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static TimeSlotEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (TimeSlotEnum slot : values()) {
            if (slot.code.equals(code)) {
                return slot;
            }
        }
        return null;
    }

    /**
     * 根据描述获取时间段代码
     * @param description 时间段描述，例如"08:00-09:00"
     * @return 对应的时间段代码，如果不存在则返回null
     */
    public static Integer toCode(String description) {
        if (description == null) {
            return null;
        }
        for (TimeSlotEnum slot : values()) {
            if (slot.getDescription().equals(description)) {
                return slot.code;
            }
        }
        return null;
    }

    public String getDescription() {
        return startTime + "-" + endTime;
    }

    /**
     * 遍历
     * @return 枚举数组
     */
    public static TimeSlotEnum[] getValues() {
        return values();
    }
}
