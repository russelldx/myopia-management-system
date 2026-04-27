package com.swpu.myopia_management.redis.key;

/**
 * 新闻文章分页查询缓存前缀
 * @date 2026/3/18
 */
public class NewsArticlePagePrefix extends BasePrefix {
    
    public NewsArticlePagePrefix(String prefix) {
        super(prefix);
    }
    
    public NewsArticlePagePrefix(String prefix, int expireSeconds) {
        super(expireSeconds, prefix);
    }
    
    /**
     * 过期时间：5 分钟 = 300 秒
     */
    private static final int TTL_5_MINUTES = 5 * 60;
    
    /**
     * 新闻文章分页查询缓存
     */
    public static NewsArticlePagePrefix NEWS_ARTICLE_PAGE = new NewsArticlePagePrefix("news:article:page:", TTL_5_MINUTES);
}
