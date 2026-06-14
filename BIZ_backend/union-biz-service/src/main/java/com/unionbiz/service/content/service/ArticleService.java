package com.unionbiz.service.content.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.content.entity.Article;
import com.unionbiz.service.content.mapper.ArticleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 文章管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class ArticleService extends ServiceImpl<ArticleMapper, Article> {

    /**
     * 分页查询文章列表
     *
     * @param pageParam  分页参数
     * @param title      文章标题（模糊查询）
     * @param categoryId 分类ID
     * @return 分页结果
     */
    public Page<Article> getArticlePage(PageParam pageParam, String title, Long categoryId) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (title != null && !title.isBlank()) {
            wrapper.like(Article::getTitle, title);
        }
        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Article::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 新增文章
     *
     * @param article 文章信息
     */
    public void addArticle(Article article) {
        save(article);
        log.info("新增文章成功，articleId: {}, title: {}", article.getId(), article.getTitle());
    }

    /**
     * 修改文章
     *
     * @param article 文章信息
     */
    public void updateArticle(Article article) {
        if (article.getId() == null) {
            throw new BusinessException("文章ID不能为空");
        }
        updateById(article);
        log.info("修改文章成功，articleId: {}", article.getId());
    }

    /**
     * 删除文章
     *
     * @param articleId 文章ID
     */
    public void deleteArticle(Long articleId) {
        if (articleId == null) {
            throw new BusinessException("文章ID不能为空");
        }
        removeById(articleId);
        log.info("删除文章成功，articleId: {}", articleId);
    }

    /**
     * 文章浏览量+1
     *
     * @param articleId 文章ID
     */
    public void incrementReadCount(Long articleId) {
        Article article = getById(articleId);
        if (article != null) {
            article.setReadCount(article.getReadCount() != null ? article.getReadCount() + 1 : 1);
            updateById(article);
        }
    }
}