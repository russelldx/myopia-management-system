package com.swpu.myopia_management.redis.key;

/**
 * TreatmentPlanPrefix
 * 干预方案缓存前缀
 * @author russell
 * @date 2026/2/6
 */
public class TreatmentPlanPrefix extends BasePrefix{
    public TreatmentPlanPrefix(String prefix) {
        super(prefix);
    }

    public TreatmentPlanPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private final static Integer TTL_12_HOURS = 12 * 60 * 60;

    public static TreatmentPlanPrefix latestTreatmentPlan = new TreatmentPlanPrefix("treatmentPlan:latest:", TTL_12_HOURS);

    public static TreatmentPlanPrefix treatmentPlan = new TreatmentPlanPrefix("treatmentPlan:", TTL_12_HOURS);

    public static TreatmentPlanPrefix getHistoryList = new TreatmentPlanPrefix("treatmentPlan:history:patientId:", TTL_12_HOURS);
}
