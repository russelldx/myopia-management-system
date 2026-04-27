package com.swpu.myopia_management.redis.key;

/**
 * ReservationPrefix
 * 预约锁前缀
 * @author russell
 * @date 2026/1/30
 */


public class ReservationPrefix extends BasePrefix{
    public ReservationPrefix(String prefix) {
        super(prefix);
    }

    public ReservationPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

//    private static final int TTL_15_SECONDS = 15;

    public static ReservationPrefix get = new ReservationPrefix("reservation:lock:");
}
