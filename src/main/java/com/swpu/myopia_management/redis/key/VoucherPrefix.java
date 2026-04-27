package com.swpu.myopia_management.redis.key;

/**
 * VoucherPrefix
 *
 * @author russell
 * @date 2026/1/30
 * @deprecated 优惠券功能已废弃
 */
@Deprecated
public class VoucherPrefix extends BasePrefix{
    public VoucherPrefix(String prefix) {
        super(prefix);
    }

    public VoucherPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private static final int TTL_12_HOURS = 12 * 60 * 60;

    public static VoucherPrefix getUserVoucher = new VoucherPrefix("voucher:userId:", TTL_12_HOURS);

    public static VoucherPrefix getVoucher = new VoucherPrefix("voucher:institution", TTL_12_HOURS);

    public static VoucherPrefix getVoucherByAppointmentId = new VoucherPrefix("voucher:appointment:", TTL_12_HOURS);

    public static VoucherPrefix getLock = new VoucherPrefix("voucher:lock:id:");
}
