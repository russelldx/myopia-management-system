package com.swpu.myopia_management.redis.key;

/**
 * MessagePrefix
 * 消息模块Redis缓存键前缀
 * @author russell
 * @date 2026/2/26
 */
public class MessagePrefix extends BasePrefix {

    private final static int TTL_7_DAYS = 7 * 24 * 60 * 60;

    /**
     * 用户未读消息数
     * key: message:unread:{userPhone}
     */
    public static final MessagePrefix UNREAD_COUNT = new MessagePrefix(TTL_7_DAYS, "message:unread:");

    public MessagePrefix(int expireSeconds, String prefix) {
        super(expireSeconds, prefix);
    }
}
