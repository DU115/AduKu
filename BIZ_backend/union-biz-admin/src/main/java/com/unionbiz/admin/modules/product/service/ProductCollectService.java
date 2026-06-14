package com.unionbiz.admin.modules.product.service;

import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品采集服务（Mock实现）
 * <p>模拟对接一号通等第三方采集接口，返回商品基本信息</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCollectService {

    private final ProductMapper productMapper;

    /**
     * 采集商品信息（Mock）
     * <p>根据来源URL模拟采集商品数据，实际生产环境对接一号通等API</p>
     *
     * @param sourceUrl 来源URL
     * @return 采集到的商品信息
     */
    public Map<String, Object> collectProduct(String sourceUrl) {
        if (sourceUrl == null || sourceUrl.isBlank()) {
            throw new BusinessException("采集URL不能为空");
        }

        log.info("开始采集商品信息，sourceUrl: {}", sourceUrl);

        // Mock采集结果 - 模拟从第三方平台采集商品数据
        Map<String, Object> result = new HashMap<>();
        result.put("name", "【采集商品】" + extractProductName(sourceUrl));
        result.put("image", "/images/collect/product_default.jpg");
        result.put("images", List.of(
                "/images/collect/product_1.jpg",
                "/images/collect/product_2.jpg",
                "/images/collect/product_3.jpg"));
        result.put("price", new BigDecimal("99.00"));
        result.put("otPrice", new BigDecimal("199.00"));
        result.put("stock", 500);
        result.put("description", "<p>这是一段采集到的商品详情描述，来源于：" + sourceUrl + "</p>");
        result.put("sourceUrl", sourceUrl);
        result.put("categoryName", "默认分类");
        result.put("brandName", "默认品牌");

        log.info("商品采集完成，sourceUrl: {}", sourceUrl);
        return result;
    }

    /**
     * 批量采集商品信息（Mock）
     *
     * @param sourceUrls 来源URL列表
     * @return 采集结果列表
     */
    public List<Map<String, Object>> batchCollect(List<String> sourceUrls) {
        if (sourceUrls == null || sourceUrls.isEmpty()) {
            throw new BusinessException("采集URL列表不能为空");
        }
        List<Map<String, Object>> results = new ArrayList<>();
        for (String url : sourceUrls) {
            try {
                results.add(collectProduct(url));
            } catch (Exception e) {
                log.error("采集失败，sourceUrl: {}", url, e);
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("sourceUrl", url);
                errorResult.put("error", e.getMessage());
                results.add(errorResult);
            }
        }
        return results;
    }

    /**
     * 将采集到的商品数据保存为商品
     *
     * @param collectData 采集数据
     * @param categoryId  分类ID
     * @param brandId     品牌ID
     * @return 保存的商品
     */
    public Product saveCollectedProduct(Map<String, Object> collectData, Long categoryId, Long brandId) {
        Product product = new Product();
        product.setName((String) collectData.get("name"));
        product.setImage((String) collectData.get("image"));
        product.setPrice((BigDecimal) collectData.get("price"));
        product.setOtPrice((BigDecimal) collectData.get("otPrice"));
        product.setStock((Integer) collectData.get("stock"));
        product.setDescription((String) collectData.get("description"));
        product.setCollectUrl((String) collectData.get("sourceUrl"));
        product.setCategoryId(categoryId);
        product.setBrandId(brandId);
        product.setIsShow(0); // 默认下架，需手动审核
        product.setSales(0);
        product.setFicti(0);
        product.setSort(0);
        product.setMerId(0L); // 平台自营

        productMapper.insert(product);
        log.info("采集商品保存成功，productId: {}, name: {}", product.getId(), product.getName());
        return product;
    }

    /**
     * 从URL中提取商品名称（模拟）
     */
    private String extractProductName(String url) {
        // 模拟从URL提取商品名称
        String[] mockNames = {"时尚简约T恤", "轻薄羽绒外套", "运动休闲裤", "经典帆布鞋", "潮流双肩包"};
        int index = Math.abs(url.hashCode()) % mockNames.length;
        return mockNames[index];
    }
}