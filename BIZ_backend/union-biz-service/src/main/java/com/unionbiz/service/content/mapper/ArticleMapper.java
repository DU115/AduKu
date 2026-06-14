package com.unionbiz.service.content.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.content.entity.Article;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文章Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}