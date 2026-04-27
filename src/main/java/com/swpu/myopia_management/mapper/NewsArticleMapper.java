package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.NewsArticle;
import org.apache.ibatis.annotations.Mapper;

/**
 * 新闻文章Mapper接口
 */
@Mapper
public interface NewsArticleMapper extends BaseMapper<NewsArticle> {
}