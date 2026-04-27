package com.swpu.myopia_management.redis.key;

/**
 * ReviewReminderPrefix
 * 复查提醒缓存前缀
 * @author russell
 * @date 2026/2/27
 */
public class ReviewReminderPrefix extends BasePrefix{
    public ReviewReminderPrefix(String prefix) {
        super(prefix);
    }

    public ReviewReminderPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private static final int TTL_8_DAYS = 8 * 24 * 60 * 60;

    public static final ReviewReminderPrefix REVIEW_REMINDER = new ReviewReminderPrefix("review:reminder", TTL_8_DAYS);
}
