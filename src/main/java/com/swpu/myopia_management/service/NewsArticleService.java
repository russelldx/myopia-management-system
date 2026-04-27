package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.model.dto.NewsArticleCreateDTO;
import com.swpu.myopia_management.model.dto.NewsArticleQueryDTO;
import com.swpu.myopia_management.model.dto.NewsArticleUpdateDTO;
import com.swpu.myopia_management.model.entity.NewsArticle;
import com.swpu.myopia_management.model.vo.NewsArticleVO;

/**
 * 新闻文章服务接口
 */
public interface NewsArticleService {

    /**
     * 创建新闻文章
     * @param createDTO 创建请求DTO
     * @return 文章ID
     */
    String createArticle(NewsArticleCreateDTO createDTO);

    /**
     * 更新新闻文章
     * @param updateDTO 更新请求DTO
     * @return 更新结果
     */
    String updateArticle(NewsArticleUpdateDTO updateDTO);

    /**
     * 删除新闻文章
     * @param articleId 文章ID
     * @return 删除结果
     */
    String deleteArticle(String articleId);

    /**
     * 分页查询新闻文章
     * @param queryDTO 查询条件
     * @return 文章分页结果
     */
    IPage<NewsArticleVO> getArticlePage(NewsArticleQueryDTO queryDTO);

    /**
     * 根据ID获取文章链接（用于家长端浏览，自动增加浏览次数）
     * @param articleId 文章ID
     * @return 文章链接
     */
    String getArticleLink(String articleId);

}