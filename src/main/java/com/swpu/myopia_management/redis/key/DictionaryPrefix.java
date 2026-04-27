package com.swpu.myopia_management.redis.key;

/**
 * DictionaryPrefix
 *
 * @author russell
 * @date 2026/2/5
 */
public class DictionaryPrefix extends BasePrefix{
    public DictionaryPrefix(String prefix) {
        super(prefix);
    }

    public DictionaryPrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }

    public static final int TTL_30_DAY = 30 * 24 * 60 * 60;

    public static DictionaryPrefix DEFAULT = new DictionaryPrefix("dict:", TTL_30_DAY);

    public static DictionaryPrefix TREATMENT = new DictionaryPrefix("dict:treatment:", TTL_30_DAY);
}
