package com.swpu.myopia_management.redis.key;

/**
 * 学生分页查询缓存前缀
 * @date 2026/3/18
 */
public class StudentPagePrefix extends BasePrefix {
    
    public StudentPagePrefix(String prefix) {
        super(prefix);
    }
    
    public StudentPagePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 学生分页查询缓存
     */
    public static StudentPagePrefix STUDENT_PAGE = new StudentPagePrefix("student:page:", TTL_5_MINUTES);
}
