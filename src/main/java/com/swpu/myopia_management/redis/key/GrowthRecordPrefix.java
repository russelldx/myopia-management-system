package com.swpu.myopia_management.redis.key;

/**
 * 眼轴记录缓存前缀
 * @date 2026/4/7
 */
public class GrowthRecordPrefix extends BasePrefix {
    
    public GrowthRecordPrefix(String prefix) {
        super(prefix);
    }
    
    public GrowthRecordPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 眼轴记录折线图数据缓存
     */
    public static GrowthRecordPrefix AXIAL_LENGTH_CHART = new GrowthRecordPrefix("growth:axial:length:chart:", TTL_5_MINUTES);
}
