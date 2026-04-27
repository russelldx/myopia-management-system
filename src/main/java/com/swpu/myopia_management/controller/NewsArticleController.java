package com.swpu.myopia_management.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.common.Result;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.model.dto.NewsArticleCreateDTO;
import com.swpu.myopia_management.model.dto.NewsArticleQueryDTO;
import com.swpu.myopia_management.model.dto.NewsArticleUpdateDTO;
import com.swpu.myopia_management.model.vo.NewsArticleVO;
import com.swpu.myopia_management.service.NewsArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 新闻文章控制器
 */
@RestController
@RequestMapping("/api/news")
@Tag(name = "新闻文章管理", description = "新闻文章相关接口")
@Slf4j
public class NewsArticleController {

    @Autowired
    private NewsArticleService newsArticleService;

    @PostMapping("/articles")
    @Operation(summary = "创建新闻文章", description = "创建新的新闻文章")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> createArticle(@RequestBody @Valid NewsArticleCreateDTO createDTO) {
        try {
            // 获取当前登录管理员的手机号
            String currentPhone = StpUtil.getLoginIdAsString();
            // 设置创建者 ID
            createDTO.setCreatorId(currentPhone);
            
            String articleId = newsArticleService.createArticle(createDTO);
            return Result.success(articleId);
        } catch (Exception e) {
            log.error("创建新闻文章失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/articles")
    @Operation(summary = "更新新闻文章", description = "更新已有的新闻文章")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> updateArticle(@RequestBody @Valid NewsArticleUpdateDTO updateDTO) {
        try {
            String result = newsArticleService.updateArticle(updateDTO);
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新新闻文章失败", e);
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/articles/{articleId}")
    @Operation(summary = "删除新闻文章", description = "删除指定的新闻文章")
    @SaCheckRole(value = {UserType.ADMIN, UserType.AREA_ADMIN}, mode = SaMode.OR)
    public Result<String> deleteArticle(
            @Parameter(description = "文章ID") @PathVariable String articleId) {
        try {
            String result = newsArticleService.deleteArticle(articleId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("删除新闻文章失败", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/articles/page")
    @Operation(summary = "分页查询新闻文章", description = "分页查询新闻文章列表，支持按标题、来源、标签等条件查询")
    public Result<IPage<NewsArticleVO>> getArticlePage(@RequestBody NewsArticleQueryDTO queryDTO) {
        try {
            IPage<NewsArticleVO> pageResult = newsArticleService.getArticlePage(queryDTO);
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("查询新闻文章列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/articles/{articleId}")
    @Operation(summary = "获取文章链接", description = "根据ID获取新闻文章链接，同时记录浏览次数")
    public Result<String> getArticleLink(
            @Parameter(description = "文章ID") @PathVariable String articleId) {
        try {
            String link = newsArticleService.getArticleLink(articleId);
            return Result.success(link);
        } catch (Exception e) {
            log.error("获取文章链接失败", e);
            return Result.error(e.getMessage());
        }
    }


}