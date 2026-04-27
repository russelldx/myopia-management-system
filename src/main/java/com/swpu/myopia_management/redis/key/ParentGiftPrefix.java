package com.swpu.myopia_management.redis.key;

/**
 * 家长礼包缓存前缀
 */
public class ParentGiftPrefix extends BasePrefix {

    public ParentGiftPrefix(String prefix) {
        super(prefix);
    }

    public ParentGiftPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    /**
     * 过期时间：30分钟 = 1800秒
     */
    private static final int TTL_30_MIN = 30 * 60;

    /**
     * 可领取礼包列表缓存（按家长手机号）
     */
    public static ParentGiftPrefix CLAIMABLE_BY_PHONE = new ParentGiftPrefix("parent_gift:claimable:", TTL_30_MIN);

    /**
     * 已领取礼包列表缓存（按家长手机号）
     */
    public static ParentGiftPrefix CLAIMED_BY_PHONE = new ParentGiftPrefix("parent_gift:claimed:", TTL_30_MIN);

    /**
     * 礼包详情缓存（按记录ID）
     */
    public static ParentGiftPrefix DETAIL_BY_ID = new ParentGiftPrefix("parent_gift:detail:", TTL_30_MIN);

    /**
     * 管理员统计缓存
     */
    public static ParentGiftPrefix ADMIN_STATISTICS = new ParentGiftPrefix("parent_gift:admin_stats:", TTL_30_MIN);

    /**
     * 医院端核销统计缓存（按机构名称）
     */
    public static ParentGiftPrefix DOCTOR_VERIFY_STATS = new ParentGiftPrefix("parent_gift:doctor_verify_stats:", TTL_30_MIN);

    /**
     * 核销记录列表缓存（按区域+分页）
     */
    public static ParentGiftPrefix VERIFY_RECORD_PAGE = new ParentGiftPrefix("parent_gift:verify_record:", TTL_30_MIN);

    /**
     * 领取记录列表缓存（按区域+分页）
     */
    public static ParentGiftPrefix CLAIM_RECORD_PAGE = new ParentGiftPrefix("parent_gift:claim_record:", TTL_30_MIN);

    /**
     * 区域患者列表缓存（按区域+分页）
     */
    public static ParentGiftPrefix AREA_PATIENT_LIST = new ParentGiftPrefix("parent_gift:area_patient:", TTL_30_MIN);
}
