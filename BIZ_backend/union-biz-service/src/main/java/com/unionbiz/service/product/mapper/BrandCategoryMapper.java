package com.unionbiz.service.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.product.entity.BrandCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 品牌分类关联Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface BrandCategoryMapper extends BaseMapper<BrandCategory> {
}