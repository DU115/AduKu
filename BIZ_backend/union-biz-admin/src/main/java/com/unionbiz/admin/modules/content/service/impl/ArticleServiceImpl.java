package com.unionbiz.admin.modules.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.content.dto.ArticleDTO;
import com.unionbiz.admin.modules.content.service.ArticleService;
import com.unionbiz.admin.modules.content.vo.ArticleVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.content.entity.Article;
import com.unionbiz.service.content.entity.ArticleCategory;
import com.unionbiz.service.content.mapper.ArticleCategoryMapper;
import com.unionbiz.service.content.mapper.ArticleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleCategoryMapper categoryMapper;

    @Override
    public R<List<ArticleVO>> listArticles(PageParam pageParam, Long categoryId, String title, Integer isShow) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(categoryId != null, Article::getCategoryId, categoryId);
        wrapper.like(title != null && !title.isEmpty(), Article::getTitle, title);
        wrapper.eq(isShow != null, Article::getIsShow, isShow);
        wrapper.eq(Article::getDelFlag, 0);
        wrapper.orderByDesc(Article::getCreateTime);

        Page<Article> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Article> result = articleMapper.selectPage(page, wrapper);

        List<ArticleVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public ArticleVO getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || article.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "文章不存在");
        }
        return convertToVO(article);
    }

    @Override
    public Long createArticle(ArticleDTO dto) {
        Article article = new Article();
        article.setCategoryId(dto.getCategoryId());
        article.setTitle(dto.getTitle());
        article.setImage(dto.getImage());
        article.setContent(dto.getContent());
        article.setDescription(dto.getDescription());
        article.setAuthor(dto.getAuthor());
        article.setReadCount(0);
        article.setSort(dto.getSort() != null ? dto.getSort() : 0);
        article.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 1);
        article.setDelFlag(0);
        articleMapper.insert(article);

        log.info("创建文章成功，文章ID: {}, 标题: {}", article.getId(), article.getTitle());
        return article.getId();
    }

    @Override
    public void updateArticle(Long id, ArticleDTO dto) {
        Article article = articleMapper.selectById(id);
        if (article == null || article.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "文章不存在");
        }

        article.setCategoryId(dto.getCategoryId());
        article.setTitle(dto.getTitle());
        article.setImage(dto.getImage());
        article.setContent(dto.getContent());
        article.setDescription(dto.getDescription());
        article.setAuthor(dto.getAuthor());
        article.setSort(dto.getSort());
        article.setIsShow(dto.getIsShow());
        articleMapper.updateById(article);
        log.info("更新文章成功，文章ID: {}", id);
    }

    @Override
    public void deleteArticle(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null || article.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "文章不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        articleMapper.deleteById(id);
        log.info("删除文章成功，文章ID: {}", id);
    }

    @Override
    public void incrementReadCount(Long id) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            article.setReadCount(article.getReadCount() + 1);
            articleMapper.updateById(article);
        }
    }

    private ArticleVO convertToVO(Article article) {
        ArticleVO vo = ArticleVO.builder()
                .id(article.getId())
                .categoryId(article.getCategoryId())
                .title(article.getTitle())
                .image(article.getImage())
                .content(article.getContent())
                .description(article.getDescription())
                .author(article.getAuthor())
                .readCount(article.getReadCount())
                .sort(article.getSort())
                .isShow(article.getIsShow())
                .createTime(article.getCreateTime())
                .build();

        // 查询分类名称
        if (article.getCategoryId() != null) {
            ArticleCategory category = categoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        return vo;
    }
}
