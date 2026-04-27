package com.swpu.myopia_management.redis.key;

/**
 * ChatRecordPrefix
 * 聊天记录相关缓存前缀
 * @author russell
 * @date 2026/3/26
 */
public class ChatRecordPrefix extends BasePrefix{
    public ChatRecordPrefix(String prefix) {
        super(prefix);
    }

    public ChatRecordPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    private final static int TTL_7_DAYS = 7 * 24 * 60 * 60;
    public static ChatRecordPrefix unreadCount = new ChatRecordPrefix("chat:unreadCount:", TTL_7_DAYS);
}
