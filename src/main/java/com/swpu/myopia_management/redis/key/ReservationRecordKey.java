package com.swpu.myopia_management.redis.key;


/**
 * ReservationRecordKey
 * 预约记录缓存键前缀
 * @author russell
 * @date 2026/1/29
 */
public class ReservationRecordKey extends BasePrefix {
    public ReservationRecordKey(String prefix) {
        super(prefix);
    }

    public ReservationRecordKey(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private static final int TTL_2_HOURS = 60 * 60 * 2;

    public static ReservationRecordKey getByPatientId = new ReservationRecordKey("reservation:record:patientId:", TTL_2_HOURS);

    public static ReservationRecordKey getByRecordId = new ReservationRecordKey("reservation:record:Id:", TTL_2_HOURS);
}
