package com.unionbiz.service.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.content.entity.ArticleCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章分类Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ArticleCategoryMapper extends BaseMapper<ArticleCategory> {
}