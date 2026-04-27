package com.swpu.myopia_management.redis.key;

/**
 * 患者分页查询缓存前缀
 * @date 2026/3/18
 */
public class PatientPagePrefix extends BasePrefix {
    
    public PatientPagePrefix(String prefix) {
        super(prefix);
    }
    
    public PatientPagePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 患者分页查询缓存
     */
    public static PatientPagePrefix PATIENT_PAGE = new PatientPagePrefix("patient:page:", TTL_5_MINUTES);
}
