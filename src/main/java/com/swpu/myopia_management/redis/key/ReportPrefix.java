package com.swpu.myopia_management.redis.key;

/**
 * 综合报告缓存前缀
 * @date 2026/4/7
 */
public class ReportPrefix extends BasePrefix {
    
    public ReportPrefix(String prefix) {
        super(prefix);
    }
    
    public ReportPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 家长端综合报告缓存
     */
    public static ReportPrefix PARENT_REPORT = new ReportPrefix("report:parent:", TTL_5_MINUTES);
    
    /**
     * 医生端综合报告缓存
     */
    public static ReportPrefix DOCTOR_REPORT = new ReportPrefix("report:doctor:", TTL_5_MINUTES);
}
