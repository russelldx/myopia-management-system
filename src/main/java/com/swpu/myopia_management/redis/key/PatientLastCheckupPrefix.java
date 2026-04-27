package com.swpu.myopia_management.redis.key;

/**
 * 患者最近检查日期缓存前缀
 * @date 2026/4/7
 */
public class PatientLastCheckupPrefix extends BasePrefix {
    
    public PatientLastCheckupPrefix(String prefix) {
        super(prefix);
    }
    
    public PatientLastCheckupPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 患者最近检查日期缓存
     */
    public static PatientLastCheckupPrefix PATIENT_LAST_CHECKUP = new PatientLastCheckupPrefix("patient:lastCheckup:", TTL_5_MINUTES);
}
