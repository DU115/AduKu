package com.unionbiz.admin.modules.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.product.dto.ProductGuaranteeDTO;
import com.unionbiz.admin.modules.product.service.ProductGuaranteeService;
import com.unionbiz.admin.modules.product.vo.ProductGuaranteeVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.ProductGuarantee;
import com.unionbiz.service.product.mapper.ProductGuaranteeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品保障服务管理实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductGuaranteeServiceImpl implements ProductGuaranteeService {

    private final ProductGuaranteeMapper guaranteeMapper;

    @Override
    public R<List<ProductGuaranteeVO>> listGuarantees(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<ProductGuarantee> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), ProductGuarantee::getName, name);
        wrapper.eq(status != null, ProductGuarantee::getStatus, status);
        wrapper.eq(ProductGuarantee::getDelFlag, 0);
        wrapper.orderByAsc(ProductGuarantee::getSort);

        Page<ProductGuarantee> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<ProductGuarantee> result = guaranteeMapper.selectPage(page, wrapper);

        List<ProductGuaranteeVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public ProductGuaranteeVO getGuaranteeById(Long id) {
        ProductGuarantee guarantee = guaranteeMapper.selectById(id);
        if (guarantee == null || guarantee.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "保障服务不存在");
        }
        return convertToVO(guarantee);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createGuarantee(ProductGuaranteeDTO dto) {
        ProductGuarantee guarantee = new ProductGuarantee();
        guarantee.setName(dto.getName());
        guarantee.setIcon(dto.getIcon());
        guarantee.setDescription(dto.getDescription());
        guarantee.setSort(dto.getSort() != null ? dto.getSort() : 0);
        guarantee.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        guaranteeMapper.insert(guarantee);
        log.info("创建保障服务成功，id: {}, name: {}", guarantee.getId(), guarantee.getName());
        return guarantee.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGuarantee(Long id, ProductGuaranteeDTO dto) {
        ProductGuarantee guarantee = guaranteeMapper.selectById(id);
        if (guarantee == null || guarantee.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "保障服务不存在");
        }
        guarantee.setName(dto.getName());
        guarantee.setIcon(dto.getIcon());
        guarantee.setDescription(dto.getDescription());
        guarantee.setSort(dto.getSort());
        guarantee.setStatus(dto.getStatus());
        guaranteeMapper.updateById(guarantee);
        log.info("更新保障服务成功，id: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGuarantee(Long id) {
        ProductGuarantee guarantee = guaranteeMapper.selectById(id);
        if (guarantee == null || guarantee.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "保障服务不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        guaranteeMapper.deleteById(id);
        log.info("删除保障服务成功，id: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        ProductGuarantee guarantee = guaranteeMapper.selectById(id);
        if (guarantee == null || guarantee.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "保障服务不存在");
        }
        guarantee.setStatus(status);
        guaranteeMapper.updateById(guarantee);
        log.info("更新保障服务状态成功，id: {}, status: {}", id, status);
    }

    @Override
    public List<ProductGuaranteeVO> listAllEnabled() {
        List<ProductGuarantee> list = guaranteeMapper.selectList(
                new LambdaQueryWrapper<ProductGuarantee>()
                        .eq(ProductGuarantee::getStatus, 1)
                        .eq(ProductGuarantee::getDelFlag, 0)
                        .orderByAsc(ProductGuarantee::getSort));
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private ProductGuaranteeVO convertToVO(ProductGuarantee guarantee) {
        return ProductGuaranteeVO.builder()
                .id(guarantee.getId())
                .name(guarantee.getName())
                .icon(guarantee.getIcon())
                .description(guarantee.getDescription())
                .sort(guarantee.getSort())
                .status(guarantee.getStatus())
                .createTime(guarantee.getCreateTime())
                .updateTime(guarantee.getUpdateTime())
                .build();
    }
}