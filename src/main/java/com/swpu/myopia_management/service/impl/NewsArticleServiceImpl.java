package com.swpu.myopia_management.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.NewsArticleMapper;
import com.swpu.myopia_management.model.dto.NewsArticleCreateDTO;
import com.swpu.myopia_management.model.dto.NewsArticleQueryDTO;
import com.swpu.myopia_management.model.dto.NewsArticleUpdateDTO;
import com.swpu.myopia_management.model.entity.Admin;
import com.swpu.myopia_management.model.entity.NewsArticle;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.vo.NewsArticleVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.NewsArticlePagePrefix;
import com.swpu.myopia_management.service.AdminService;
import com.swpu.myopia_management.service.NewsArticleService;
import com.swpu.myopia_management.util.SessionUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 新闻文章服务实现类
 */
@Service
@Slf4j
public class NewsArticleServiceImpl extends ServiceImpl<NewsArticleMapper, NewsArticle> implements NewsArticleService {

    @Resource
    private RedisService redisService;

    @Resource
    private AdminService adminService;

    @Override
    @Transactional
    public String createArticle(NewsArticleCreateDTO createDTO) {
        // 检查标题是否重复
        LambdaQueryWrapper<NewsArticle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NewsArticle::getTitle, createDTO.getTitle());
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException("文章标题已存在");
        }

        NewsArticle article = new NewsArticle();
        BeanUtils.copyProperties(createDTO, article);
        
        // 设置创建者 ID
        article.setCreatorId(createDTO.getCreatorId());
        
        // 处理标签列表
        if (createDTO.getTagIds() != null && !createDTO.getTagIds().isEmpty()) {
            String tags = String.join(",", createDTO.getTagIds());
            article.setTags(tags);
        }

        // 处理发布时间
        if (StringUtils.hasText(createDTO.getPublishTime())) {
            article.setPublishTime(LocalDateTime.parse(createDTO.getPublishTime()));
        } else if (createDTO.getStatus() == 1) { // 发布状态
            article.setPublishTime(LocalDateTime.now());
        }

        this.save(article);
                
        // 清理新闻文章分页缓存
        redisService.deleteByPattern(NewsArticlePagePrefix.NEWS_ARTICLE_PAGE);
                
        log.info("创建新闻文章成功：title={}", createDTO.getTitle());
        return article.getId();
    }

    @Override
    @Transactional
    public String updateArticle(NewsArticleUpdateDTO updateDTO) {
        NewsArticle article = this.getById(updateDTO.getId());
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        // 获取当前登录用户信息
        User currentUser = (User) SessionUtil.getUserInfo();
        if (currentUser == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }

        // 区域管理员只能更新自己创建的文章
        if (UserType.AREA_ADMIN.equals(currentUser.getRole())) {
            if (!currentUser.getId().equals(article.getCreatorId())) {
                throw new BusinessException("区域管理员只能更新自己创建的文章");
            }
        }

        // 检查标题是否重复（排除自己）
        if (StringUtils.hasText(updateDTO.getTitle())) {
            LambdaQueryWrapper<NewsArticle> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(NewsArticle::getTitle, updateDTO.getTitle())
                       .ne(NewsArticle::getId, updateDTO.getId());
            if (this.count(queryWrapper) > 0) {
                throw new BusinessException("文章标题已存在");
            }
        }

        BeanUtils.copyProperties(updateDTO, article, "id");

        // 处理标签列表
        if (updateDTO.getTagIds() != null) {
            String tags = String.join(",", updateDTO.getTagIds());
            article.setTags(tags);
        }

        // 处理发布时间
        if (StringUtils.hasText(updateDTO.getPublishTime())) {
            article.setPublishTime(LocalDateTime.parse(updateDTO.getPublishTime()));
        } else if (updateDTO.getStatus() != null && updateDTO.getStatus() == 1) { // 发布状态
            if (article.getPublishTime() == null) {
                article.setPublishTime(LocalDateTime.now());
            }
        }

        this.updateById(article);
                
        // 清理新闻文章分页缓存
        redisService.deleteByPattern(NewsArticlePagePrefix.NEWS_ARTICLE_PAGE);
                
        log.info("更新新闻文章成功：id={}", updateDTO.getId());
        return "文章更新成功";
    }

    @Override
    @Transactional
    public String deleteArticle(String articleId) {
        NewsArticle article = this.getById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        // 获取当前登录用户信息
        User currentUser = (User) SessionUtil.getUserInfo();
        if (currentUser == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }

        // 区域管理员只能删除自己创建的文章
        if (UserType.AREA_ADMIN.equals(currentUser.getRole())) {
            if (!currentUser.getId().equals(article.getCreatorId())) {
                throw new BusinessException("区域管理员只能删除自己创建的文章");
            }
        }

        this.removeById(articleId);
                
        // 清理新闻文章分页缓存
        redisService.deleteByPattern(NewsArticlePagePrefix.NEWS_ARTICLE_PAGE);
                
        log.info("删除新闻文章成功：id={}", articleId);
        return "文章删除成功";
    }

    @Override
    public IPage<NewsArticleVO> getArticlePage(NewsArticleQueryDTO queryDTO) {
        // 获取当前登录用户信息
        User currentUser = (User) SessionUtil.getUserInfo();
        
        // 如果是区域管理员，强制添加创建者 ID 为当前用户的条件
        if (currentUser != null && UserType.AREA_ADMIN.equals(currentUser.getRole())) {
            return getArticlePageInternal(queryDTO, currentUser.getId());
        }
        
        return getArticlePageInternal(queryDTO, null);
    }
    
    /**
     * 内部方法：执行实际的分页查询
     * @param queryDTO 查询条件
     * @param creatorId 创建者 ID（区域管理员专用，超级管理员传 null）
     */
    private IPage<NewsArticleVO> getArticlePageInternal(NewsArticleQueryDTO queryDTO, String creatorId) {
        // 生成缓存 Key（基于查询条件的 JSON）
        String cacheKey = JSONUtil.toJsonStr(queryDTO);
        
        // 先尝试从缓存获取
        IPage<NewsArticleVO> cachedResult = redisService.get(NewsArticlePagePrefix.NEWS_ARTICLE_PAGE, cacheKey, IPage.class);
        if (cachedResult != null) {
            log.info("从缓存中获取新闻文章分页数据：{}", cacheKey);
            return cachedResult;
        }
        
        log.info("从数据库中查询新闻文章分页数据：{}", cacheKey);
        Page<NewsArticle> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<NewsArticle> queryWrapper = new LambdaQueryWrapper<>();
        
        // 模糊查询标题
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(NewsArticle::getTitle, queryDTO.getTitle());
        }
        
        // 模糊查询来源
        if (StringUtils.hasText(queryDTO.getSource())) {
            queryWrapper.like(NewsArticle::getSource, queryDTO.getSource());
        }
        
        // 精确查询标签
        if (StringUtils.hasText(queryDTO.getTagId())) {
            queryWrapper.like(NewsArticle::getTags, queryDTO.getTagId());
        }
        
        // 区域管理员只能查看自己创建的文章
        if (creatorId != null) {
            queryWrapper.eq(NewsArticle::getCreatorId, creatorId);
        }
        
        // 模糊查询创建者姓名
        if (StringUtils.hasText(queryDTO.getCreatorName())) {
            // 先根据姓名模糊查询管理员
            LambdaQueryWrapper<Admin> adminQueryWrapper = new LambdaQueryWrapper<>();
            adminQueryWrapper.like(Admin::getName, queryDTO.getCreatorName());
            List<Admin> admins = adminService.list(adminQueryWrapper);
            
            if (!admins.isEmpty()) {
                // 提取管理员 ID 列表
                List<String> adminIds = admins.stream()
                        .map(Admin::getId)
                        .collect(Collectors.toList());
                
                // 使用 IN 条件查询文章
                queryWrapper.in(NewsArticle::getCreatorId, adminIds);
            } else {
                // 如果没有匹配的管理员，返回空结果
                Page<NewsArticleVO> emptyPage = new Page<>(queryDTO.getCurrent(), queryDTO.getSize(), 0);
                emptyPage.setRecords(List.of());
                return emptyPage;
            }
        }
        
        // 状态查询
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(NewsArticle::getStatus, queryDTO.getStatus());
        }
        
        // 排序
        String orderBy = queryDTO.getOrderBy();
        String orderDirection = queryDTO.getOrderDirection();
        if ("publish_time".equals(orderBy)) {
            queryWrapper.orderBy(true, "desc".equals(orderDirection), NewsArticle::getPublishTime);
        } else if ("created_at".equals(orderBy)) {
            queryWrapper.orderBy(true, "desc".equals(orderDirection), NewsArticle::getCreatedAt);
        } else if ("view_count".equals(orderBy)) {
            queryWrapper.orderBy(true, "desc".equals(orderDirection), NewsArticle::getViewCount);
        } else {
            queryWrapper.orderByDesc(NewsArticle::getPublishTime);
        }

        IPage<NewsArticle> articlePage = this.page(page, queryWrapper);
        
        // 转换为VO
        Page<NewsArticleVO> voPage = new Page<>(articlePage.getCurrent(), articlePage.getSize(), articlePage.getTotal());
        List<NewsArticleVO> voList = articlePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        // 存入缓存
        redisService.set(NewsArticlePagePrefix.NEWS_ARTICLE_PAGE, cacheKey, voPage);
        log.info("新闻文章分页数据已存入缓存：{}", cacheKey);
        
        return voPage;
    }

    

    @Override
    public String getArticleLink(String articleId) {
        NewsArticle article = this.getById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        
        // 增加浏览次数
        article.setViewCount(article.getViewCount() + 1);
        this.updateById(article);
        
        // 返回文章链接
        return article.getLink();
    }

    
    /**
     * 转换为 VO 对象
     */
    private NewsArticleVO convertToVO(NewsArticle article) {
        NewsArticleVO vo = new NewsArticleVO();
        BeanUtils.copyProperties(article, vo);
        
        // 处理状态描述
        if (article.getStatus() != null) {
            switch (article.getStatus()) {
                case 0: vo.setStatusDesc("草稿"); break;
                case 1: vo.setStatusDesc("已发布"); break;
                case 2: vo.setStatusDesc("已下架"); break;
                default: vo.setStatusDesc("未知");
            }
        }
        
        // 处理标签
        if (StringUtils.hasText(article.getTags())) {
            List<String> tagList = Arrays.asList(article.getTags().split(","));
            vo.setTags(tagList);
        }
        
        // 查询创建者姓名
        if (StringUtils.hasText(article.getCreatorId())) {
            Admin admin = adminService.getById(article.getCreatorId());
            if (admin != null) {
                vo.setCreatorName(admin.getName());
            }
        }
        
        return vo;
    }
}
