package com.swpu.myopia_management.redis.key;


/**
 * AvailableAppointmentSlotKey
 * 可预约号源前缀
 * @author russell
 * @date 2026/1/29
 */
public class AvailableAppointmentSlotKey extends BasePrefix{
    public AvailableAppointmentSlotKey(String prefix) {
        super(prefix);
    }
    public AvailableAppointmentSlotKey(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    public static AvailableAppointmentSlotKey get = new AvailableAppointmentSlotKey("numberSource:");
}
