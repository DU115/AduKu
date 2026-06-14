package com.unionbiz.admin.modules.product.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.unionbiz.admin.modules.product.dto.ProductExportVO;
import com.unionbiz.admin.modules.product.dto.ProductImportDTO;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品Excel导入导出服务
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductExcelService {

    private final ProductMapper productMapper;

    /**
     * 导出商品数据到Excel
     *
     * @param response HTTP响应
     */
    public void exportProducts(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("商品数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")), StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            // 查询所有商品
            List<Product> products = productMapper.selectList(null);
            List<ProductExportVO> exportList = new ArrayList<>(products.size());
            for (Product p : products) {
                ProductExportVO vo = new ProductExportVO();
                vo.setId(p.getId());
                vo.setName(p.getName());
                vo.setCategoryId(p.getCategoryId());
                vo.setBrandId(p.getBrandId());
                vo.setPrice(p.getPrice());
                vo.setOtPrice(p.getOtPrice());
                vo.setStock(p.getStock());
                vo.setSales(p.getSales());
                vo.setFicti(p.getFicti());
                vo.setIsShowText(p.getIsShow() != null && p.getIsShow() == 1 ? "上架" : "下架");
                vo.setTag(p.getTag());
                vo.setSort(p.getSort());
                vo.setCreateTime(p.getCreateTime() != null ? p.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                exportList.add(vo);
            }

            EasyExcel.write(response.getOutputStream(), ProductExportVO.class).sheet("商品数据").doWrite(exportList);
            log.info("商品数据导出成功，共{}条", exportList.size());
        } catch (IOException e) {
            log.error("商品数据导出失败", e);
            throw new BusinessException("商品数据导出失败");
        }
    }

    /**
     * 从Excel导入商品数据
     *
     * @param file Excel文件
     * @return 导入成功的数量
     */
    public int importProducts(MultipartFile file) {
        try {
            List<ProductImportDTO> importList = new ArrayList<>();
            EasyExcel.read(file.getInputStream(), ProductImportDTO.class,
                    new PageReadListener<ProductImportDTO>(dataList -> importList.addAll(dataList))
            ).sheet().doRead();

            if (importList.isEmpty()) {
                throw new BusinessException("导入文件为空");
            }

            int count = 0;
            for (ProductImportDTO dto : importList) {
                Product product = new Product();
                product.setName(dto.getName());
                product.setCategoryId(dto.getCategoryId());
                product.setBrandId(dto.getBrandId());
                product.setPrice(dto.getPrice());
                product.setOtPrice(dto.getOtPrice());
                product.setStock(dto.getStock());
                product.setSales(0);
                product.setFicti(dto.getFicti() != null ? dto.getFicti() : 0);
                product.setTag(dto.getTag());
                product.setSort(dto.getSort() != null ? dto.getSort() : 0);
                product.setIsShow(0);
                productMapper.insert(product);
                count++;
            }

            log.info("商品数据导入成功，共导入{}条", count);
            return count;
        } catch (IOException e) {
            log.error("商品数据导入失败", e);
            throw new BusinessException("商品数据导入失败：" + e.getMessage());
        }
    }
}