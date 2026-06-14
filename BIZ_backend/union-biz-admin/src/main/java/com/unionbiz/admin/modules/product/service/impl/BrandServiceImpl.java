package com.unionbiz.admin.modules.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.product.dto.BrandDTO;
import com.unionbiz.admin.modules.product.service.BrandService;
import com.unionbiz.admin.modules.product.vo.BrandVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Brand;
import com.unionbiz.service.product.entity.BrandCategory;
import com.unionbiz.service.product.mapper.BrandCategoryMapper;
import com.unionbiz.service.product.mapper.BrandMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 品牌管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandMapper brandMapper;
    private final BrandCategoryMapper brandCategoryMapper;

    @Override
    public R<List<BrandVO>> listBrands(PageParam pageParam, String name, Integer isShow) {
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), Brand::getName, name);
        wrapper.eq(isShow != null, Brand::getIsShow, isShow);
        wrapper.orderByAsc(Brand::getSort);

        Page<Brand> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Brand> result = brandMapper.selectPage(page, wrapper);

        List<BrandVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public BrandVO getBrandById(Long id) {
        Brand brand = brandMapper.selectById(id);
        if (brand == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "品牌不存在");
        }
        return convertToVO(brand);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBrand(BrandDTO dto) {
        Brand brand = new Brand();
        brand.setName(dto.getName());
        brand.setLogo(dto.getLogo());
        brand.setSort(dto.getSort() != null ? dto.getSort() : 0);
        brand.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 1);
        brandMapper.insert(brand);

        // 保存品牌分类关联
        saveBrandCategories(brand.getId(), dto.getCategoryIds());
        log.info("创建品牌成功，品牌ID: {}, 品牌名称: {}", brand.getId(), brand.getName());
        return brand.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBrand(Long id, BrandDTO dto) {
        Brand brand = brandMapper.selectById(id);
        if (brand == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "品牌不存在");
        }

        brand.setName(dto.getName());
        brand.setLogo(dto.getLogo());
        brand.setSort(dto.getSort());
        brand.setIsShow(dto.getIsShow());
        brandMapper.updateById(brand);

        // 更新品牌分类关联
        brandCategoryMapper.delete(
                new LambdaQueryWrapper<BrandCategory>().eq(BrandCategory::getBrandId, id));
        saveBrandCategories(id, dto.getCategoryIds());
        log.info("更新品牌成功，品牌ID: {}", id);
    }

    @Override
    public void deleteBrand(Long id) {
        Brand brand = brandMapper.selectById(id);
        if (brand == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "品牌不存在");
        }
        brandMapper.deleteById(id);
        brandCategoryMapper.delete(
                new LambdaQueryWrapper<BrandCategory>().eq(BrandCategory::getBrandId, id));
        log.info("删除品牌成功，品牌ID: {}", id);
    }

    private void saveBrandCategories(Long brandId, List<Long> categoryIds) {
        if (categoryIds != null && !categoryIds.isEmpty()) {
            for (Long categoryId : categoryIds) {
                BrandCategory bc = new BrandCategory();
                bc.setBrandId(brandId);
                bc.setCategoryId(categoryId);
                brandCategoryMapper.insert(bc);
            }
        }
    }

    private BrandVO convertToVO(Brand brand) {
        BrandVO vo = BrandVO.builder()
                .id(brand.getId())
                .name(brand.getName())
                .logo(brand.getLogo())
                .sort(brand.getSort())
                .isShow(brand.getIsShow())
                .createTime(brand.getCreateTime())
                .build();

        // 查询关联分类
        List<BrandCategory> bcs = brandCategoryMapper.selectList(
                new LambdaQueryWrapper<BrandCategory>().eq(BrandCategory::getBrandId, brand.getId()));
        vo.setCategoryIds(bcs.stream().map(BrandCategory::getCategoryId).collect(Collectors.toList()));
        return vo;
    }
}
