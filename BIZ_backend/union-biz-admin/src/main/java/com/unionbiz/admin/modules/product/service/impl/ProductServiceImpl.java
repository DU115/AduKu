package com.unionbiz.admin.modules.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.product.dto.ProductDTO;
import com.unionbiz.admin.modules.product.dto.ProductQueryDTO;
import com.unionbiz.admin.modules.product.service.ProductService;
import com.unionbiz.admin.modules.product.vo.ProductVO;
import com.unionbiz.common.dto.PageResult;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Brand;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.entity.ProductCategory;
import com.unionbiz.service.product.mapper.BrandMapper;
import com.unionbiz.service.product.mapper.ProductCategoryMapper;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductCategoryMapper categoryMapper;
    private final BrandMapper brandMapper;

    @Value("${file.base-url:http://localhost:8080/uploads}")
    private String fileBaseUrl;

    @Override
    public R<PageResult<ProductVO>> listProducts(ProductQueryDTO queryDTO) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(queryDTO.getName() != null, Product::getName, queryDTO.getName());
        wrapper.eq(queryDTO.getCategoryId() != null, Product::getCategoryId, queryDTO.getCategoryId());
        wrapper.eq(queryDTO.getBrandId() != null, Product::getBrandId, queryDTO.getBrandId());
        wrapper.eq(queryDTO.getIsShow() != null, Product::getIsShow, queryDTO.getIsShow());
        wrapper.eq(Product::getDelFlag, 0);
        wrapper.orderByDesc(Product::getCreateTime);

        Page<Product> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<Product> result = productMapper.selectPage(page, wrapper);

        List<ProductVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        PageResult<ProductVO> pageResult = new PageResult<>(voList, result.getTotal(), result.getCurrent(), result.getSize());
        return R.ok(pageResult);
    }

    @Override
    public ProductVO getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_FOUND);
        }
        return convertToVO(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProduct(ProductDTO dto) {
        Product product = new Product();
        product.setCategoryId(dto.getCategoryId());
        product.setBrandId(dto.getBrandId());
        product.setName(dto.getName());
        product.setImage(dto.getImage());
        product.setImages(dto.getImages());
        product.setPrice(dto.getPrice());
        product.setOtPrice(dto.getOtPrice());
        product.setStock(dto.getStock());
        product.setSales(0);
        product.setFicti(dto.getFicti() != null ? dto.getFicti() : 0);
        product.setSort(dto.getSort() != null ? dto.getSort() : 0);
        product.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 0);
        product.setDescription(dto.getDescription());
        product.setDelFlag(0);
        productMapper.insert(product);

        log.info("创建商品成功，商品ID: {}, 商品名称: {}", product.getId(), product.getName());
        return product.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProduct(Long id, ProductDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_FOUND);
        }

        product.setCategoryId(dto.getCategoryId());
        product.setBrandId(dto.getBrandId());
        product.setName(dto.getName());
        product.setImage(dto.getImage());
        product.setImages(dto.getImages());
        product.setPrice(dto.getPrice());
        product.setOtPrice(dto.getOtPrice());
        product.setStock(dto.getStock());
        product.setFicti(dto.getFicti());
        product.setSort(dto.getSort());
        product.setIsShow(dto.getIsShow());
        product.setDescription(dto.getDescription());
        productMapper.updateById(product);
        log.info("更新商品成功，商品ID: {}", id);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_FOUND);
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        productMapper.deleteById(id);
        log.info("删除商品成功，商品ID: {}", id);
    }

    @Override
    public void auditProduct(Long id, Integer isShow) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.PRODUCT_NOT_FOUND);
        }
        product.setIsShow(isShow);
        productMapper.updateById(product);
        log.info("商品审核成功，商品ID: {}, 状态: {}", id, isShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAudit(List<Long> ids, Integer isShow) {
        for (Long id : ids) {
            Product product = productMapper.selectById(id);
            if (product != null && product.getDelFlag() == 0) {
                product.setIsShow(isShow);
                productMapper.updateById(product);
            }
        }
        log.info("批量审核商品成功，商品IDs: {}, 状态: {}", ids, isShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        for (Long id : ids) {
            Product product = productMapper.selectById(id);
            if (product != null) {
                // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
                productMapper.deleteById(id);
            }
        }
        log.info("批量删除商品成功，商品IDs: {}", ids);
    }

    private ProductVO convertToVO(Product product) {
        ProductVO vo = ProductVO.builder()
                .id(product.getId())
                .categoryId(product.getCategoryId())
                .brandId(product.getBrandId())
                .name(product.getName())
                .image(resolveImageUrl(product.getImage()))
                .images(resolveImageUrls(product.getImages()))
                .price(product.getPrice())
                .otPrice(product.getOtPrice())
                .stock(product.getStock())
                .sales(product.getSales())
                .ficti(product.getFicti())
                .sort(product.getSort())
                .isShow(product.getIsShow())
                .description(product.getDescription())
                .createTime(product.getCreateTime())
                .build();

        // 查询分类名称
        if (product.getCategoryId() != null) {
            ProductCategory category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        // 查询品牌名称
        if (product.getBrandId() != null) {
            Brand brand = brandMapper.selectById(product.getBrandId());
            if (brand != null) {
                vo.setBrandName(brand.getName());
            }
        }

        return vo;
    }

    /**
     * 解析图片URL：如果是相对路径，则拼接文件服务基础URL
     *
     * @param imageUrl 数据库中存储的图片路径
     * @return 完整的图片访问URL
     */
    private String resolveImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        // 已经是完整的HTTP/HTTPS URL，直接返回
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl;
        }
        // 相对路径，拼接基础URL
        String normalizedPath = imageUrl.startsWith("/") ? imageUrl : "/" + imageUrl;
        return fileBaseUrl + normalizedPath;
    }

    /**
     * 解析多张图片URL列表，将相对路径拼接为完整URL
     *
     * @param imageUrls 数据库中存储的图片URL列表
     * @return 处理后的图片URL列表
     */
    private List<String> resolveImageUrls(List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return imageUrls;
        }
        return imageUrls.stream()
                .map(this::resolveImageUrl)
                .collect(Collectors.toList());
    }
}
