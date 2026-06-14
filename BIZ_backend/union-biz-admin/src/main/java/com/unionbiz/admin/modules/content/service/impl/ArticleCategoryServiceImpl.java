package com.unionbiz.admin.modules.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.content.dto.ArticleCategoryDTO;
import com.unionbiz.admin.modules.content.service.ArticleCategoryService;
import com.unionbiz.admin.modules.content.vo.ArticleCategoryVO;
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
 * 文章分类服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleCategoryServiceImpl implements ArticleCategoryService {

    private final ArticleCategoryMapper categoryMapper;
    private final ArticleMapper articleMapper;

    @Override
    public R<List<ArticleCategoryVO>> listCategories(String name, Integer isShow) {
        LambdaQueryWrapper<ArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), ArticleCategory::getName, name);
        wrapper.eq(isShow != null, ArticleCategory::getIsShow, isShow);
        wrapper.eq(ArticleCategory::getDelFlag, 0);
        wrapper.orderByAsc(ArticleCategory::getSort);

        List<ArticleCategory> categories = categoryMapper.selectList(wrapper);
        List<ArticleCategoryVO> voList = categories.stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public ArticleCategoryVO getCategoryById(Long id) {
        ArticleCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "文章分类不存在");
        }
        return convertToVO(category);
    }

    @Override
    public Long createCategory(ArticleCategoryDTO dto) {
        ArticleCategory category = new ArticleCategory();
        category.setName(dto.getName());
        category.setIcon(dto.getIcon());
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        category.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 1);
        category.setDelFlag(0);
        categoryMapper.insert(category);

        log.info("创建文章分类成功，分类ID: {}, 分类名称: {}", category.getId(), category.getName());
        return category.getId();
    }

    @Override
    public void updateCategory(Long id, ArticleCategoryDTO dto) {
        ArticleCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "文章分类不存在");
        }

        category.setName(dto.getName());
        category.setIcon(dto.getIcon());
        category.setSort(dto.getSort());
        category.setIsShow(dto.getIsShow());
        categoryMapper.updateById(category);
        log.info("更新文章分类成功，分类ID: {}", id);
    }

    @Override
    public void deleteCategory(Long id) {
        ArticleCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "文章分类不存在");
        }

        // 检查分类下是否有文章
        long articleCount = articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getCategoryId, id).eq(Article::getDelFlag, 0));
        if (articleCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该分类下存在文章，无法删除");
        }

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        categoryMapper.deleteById(id);
        log.info("删除文章分类成功，分类ID: {}", id);
    }

    private ArticleCategoryVO convertToVO(ArticleCategory category) {
        ArticleCategoryVO vo = ArticleCategoryVO.builder()
                .id(category.getId())
                .name(category.getName())
                .icon(category.getIcon())
                .sort(category.getSort())
                .isShow(category.getIsShow())
                .createTime(category.getCreateTime())
                .build();

        // 查询分类文章数
        long articleCount = articleMapper.selectCount(
                new LambdaQueryWrapper<Article>().eq(Article::getCategoryId, category.getId()).eq(Article::getDelFlag, 0));
        vo.setArticleCount(articleCount);

        return vo;
    }
}
