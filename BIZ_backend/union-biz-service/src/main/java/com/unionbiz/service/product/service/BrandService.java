package com.unionbiz.service.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Brand;
import com.unionbiz.service.product.mapper.BrandMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 品牌管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class BrandService extends ServiceImpl<BrandMapper, Brand> {

    /**
     * 分页查询品牌列表
     */
    public Page<Brand> getBrandPage(PageParam pageParam, String name, Integer isShow) {
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(Brand::getName, name);
        }
        if (isShow != null) {
            wrapper.eq(Brand::getIsShow, isShow);
        }
        wrapper.orderByAsc(Brand::getSort);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 新增品牌
     */
    public void addBrand(Brand brand) {
        save(brand);
        log.info("新增品牌成功，brandId: {}, name: {}", brand.getId(), brand.getName());
    }

    /**
     * 修改品牌
     */
    public void updateBrand(Brand brand) {
        if (brand.getId() == null) {
            throw new BusinessException("品牌ID不能为空");
        }
        updateById(brand);
        log.info("修改品牌成功，brandId: {}", brand.getId());
    }

    /**
     * 删除品牌
     */
    public void deleteBrand(Long brandId) {
        if (brandId == null) {
            throw new BusinessException("品牌ID不能为空");
        }
        removeById(brandId);
        log.info("删除品牌成功，brandId: {}", brandId);
    }
}