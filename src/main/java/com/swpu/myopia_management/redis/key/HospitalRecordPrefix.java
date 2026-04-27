package com.swpu.myopia_management.redis.key;

/**
 * HospitalRecordPrefix
 * 医院统计信息缓存前缀
 * @author russell
 * @date 2026/2/10
 */
public class HospitalRecordPrefix extends BasePrefix{
    public HospitalRecordPrefix(String prefix) {
        super(prefix);
    }

    public HospitalRecordPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private static final Integer TTL_1_HOURS = 60 * 60;
    public static HospitalRecordPrefix appointmentScheduleList = new HospitalRecordPrefix("hospital:appointment:list:", TTL_1_HOURS);
    public static HospitalRecordPrefix appointmentScheduleCountToday = new HospitalRecordPrefix("hospital:appointment:count:today:id:");

    public static HospitalRecordPrefix interventionCountMonthly = new HospitalRecordPrefix("hospital:intervention:count:monthly:id:");

    public static HospitalRecordPrefix appointmentScheduleDetailToday = new HospitalRecordPrefix("hospital:appointment:detail:today:id:");

    public static HospitalRecordPrefix interventionDetailMonthly = new HospitalRecordPrefix("hospital:intervention:detail:monthly:id:");

    public static HospitalRecordPrefix voucherUsageToday = new HospitalRecordPrefix("hospital:voucher:usage:today:id:");

    /** 优惠券本月使用统计缓存，到月底过期 */
    public static HospitalRecordPrefix voucherUsageMonthly = new HospitalRecordPrefix("hospital:voucher:usage:monthly:id:");

    /** 优惠券总使用统计缓存，永不过期 */
    public static HospitalRecordPrefix voucherUsageTotal = new HospitalRecordPrefix("hospital:voucher:usage:total:id:");
}
