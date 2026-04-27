package com.swpu.myopia_management.redis.key;

/**
 * 仪表盘统计数据缓存前缀
 * @author russell
 * @date 2026/3/11
 */
public class DashboardStatisticsPrefix extends BasePrefix {
    
    public DashboardStatisticsPrefix(String prefix) {
        super(prefix);
    }
    
    public DashboardStatisticsPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：10分种
     */
    private static final Integer TTL_23_HOURS_50_MINUTES = 10 * 60;
    
    /**
     * 仪表盘统计数据
     */
    public static DashboardStatisticsPrefix STATISTICS = new DashboardStatisticsPrefix("dashboard:statistics:", TTL_23_HOURS_50_MINUTES);
}
