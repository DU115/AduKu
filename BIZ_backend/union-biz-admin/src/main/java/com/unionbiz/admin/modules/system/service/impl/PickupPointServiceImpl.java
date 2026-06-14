package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.system.dto.PickupPointDTO;
import com.unionbiz.admin.modules.system.service.PickupPointService;
import com.unionbiz.admin.modules.system.vo.PickupPointVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.PickupPoint;
import com.unionbiz.service.system.entity.Verifier;
import com.unionbiz.service.system.mapper.PickupPointMapper;
import com.unionbiz.service.system.mapper.VerifierMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 提货点管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PickupPointServiceImpl implements PickupPointService {

    private final PickupPointMapper pickupPointMapper;
    private final VerifierMapper verifierMapper;

    @Override
    public R<List<PickupPointVO>> listPickupPoints(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<PickupPoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), PickupPoint::getName, name);
        wrapper.eq(status != null, PickupPoint::getStatus, status);
        wrapper.eq(PickupPoint::getDelFlag, 0);
        wrapper.orderByAsc(PickupPoint::getSort);

        Page<PickupPoint> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<PickupPoint> result = pickupPointMapper.selectPage(page, wrapper);

        List<PickupPointVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public PickupPointVO getPickupPointById(Long id) {
        PickupPoint pickupPoint = pickupPointMapper.selectById(id);
        if (pickupPoint == null || pickupPoint.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "提货点不存在");
        }
        return convertToVO(pickupPoint);
    }

    @Override
    public List<PickupPointVO> listAllEnabled() {
        List<PickupPoint> list = pickupPointMapper.selectList(
                new LambdaQueryWrapper<PickupPoint>()
                        .eq(PickupPoint::getStatus, 1)
                        .eq(PickupPoint::getDelFlag, 0)
                        .orderByAsc(PickupPoint::getSort));
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPickupPoint(PickupPointDTO dto) {
        PickupPoint pickupPoint = new PickupPoint();
        pickupPoint.setName(dto.getName());
        pickupPoint.setAddress(dto.getAddress());
        pickupPoint.setPhone(dto.getPhone());
        pickupPoint.setProvince(dto.getProvince());
        pickupPoint.setCity(dto.getCity());
        pickupPoint.setDistrict(dto.getDistrict());
        pickupPoint.setLongitude(dto.getLongitude());
        pickupPoint.setLatitude(dto.getLatitude());
        pickupPoint.setWorkTime(dto.getWorkTime());
        pickupPoint.setDescription(dto.getDescription());
        pickupPoint.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        pickupPoint.setSort(dto.getSort() != null ? dto.getSort() : 0);
        pickupPoint.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        pickupPoint.setDelFlag(0);
        pickupPointMapper.insert(pickupPoint);

        // 如果设置为默认，取消其他默认
        if (Integer.valueOf(1).equals(pickupPoint.getIsDefault())) {
            cancelOtherDefault(pickupPoint.getId());
        }

        log.info("创建提货点成功，提货点ID: {}, 名称: {}", pickupPoint.getId(), pickupPoint.getName());
        return pickupPoint.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePickupPoint(Long id, PickupPointDTO dto) {
        PickupPoint pickupPoint = pickupPointMapper.selectById(id);
        if (pickupPoint == null || pickupPoint.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "提货点不存在");
        }

        pickupPoint.setName(dto.getName());
        pickupPoint.setAddress(dto.getAddress());
        pickupPoint.setPhone(dto.getPhone());
        pickupPoint.setProvince(dto.getProvince());
        pickupPoint.setCity(dto.getCity());
        pickupPoint.setDistrict(dto.getDistrict());
        pickupPoint.setLongitude(dto.getLongitude());
        pickupPoint.setLatitude(dto.getLatitude());
        pickupPoint.setWorkTime(dto.getWorkTime());
        pickupPoint.setDescription(dto.getDescription());
        pickupPoint.setIsDefault(dto.getIsDefault());
        pickupPoint.setSort(dto.getSort());
        pickupPoint.setStatus(dto.getStatus());
        pickupPointMapper.updateById(pickupPoint);

        // 如果设置为默认，取消其他默认
        if (Integer.valueOf(1).equals(pickupPoint.getIsDefault())) {
            cancelOtherDefault(pickupPoint.getId());
        }

        log.info("更新提货点成功，提货点ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePickupPoint(Long id) {
        PickupPoint pickupPoint = pickupPointMapper.selectById(id);
        if (pickupPoint == null || pickupPoint.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "提货点不存在");
        }
        // 检查是否有关联的核销员
        long verifierCount = verifierMapper.selectCount(
                new LambdaQueryWrapper<Verifier>()
                        .eq(Verifier::getPickupPointId, id)
                        .eq(Verifier::getDelFlag, 0));
        if (verifierCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该提货点下存在核销员，请先移除核销员");
        }

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        pickupPointMapper.deleteById(id);
        log.info("删除提货点成功，提货点ID: {}", id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        PickupPoint pickupPoint = pickupPointMapper.selectById(id);
        if (pickupPoint == null || pickupPoint.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "提货点不存在");
        }
        pickupPoint.setStatus(status);
        pickupPointMapper.updateById(pickupPoint);
        log.info("修改提货点状态，提货点ID: {}, 状态: {}", id, status);
    }

    /**
     * 取消其他默认提货点
     */
    private void cancelOtherDefault(Long currentId) {
        List<PickupPoint> defaults = pickupPointMapper.selectList(
                new LambdaQueryWrapper<PickupPoint>()
                        .eq(PickupPoint::getIsDefault, 1)
                        .ne(PickupPoint::getId, currentId)
                        .eq(PickupPoint::getDelFlag, 0));
        for (PickupPoint pp : defaults) {
            pp.setIsDefault(0);
            pickupPointMapper.updateById(pp);
        }
    }

    /**
     * 实体转VO
     */
    private PickupPointVO convertToVO(PickupPoint pp) {
        return PickupPointVO.builder()
                .id(pp.getId())
                .name(pp.getName())
                .address(pp.getAddress())
                .phone(pp.getPhone())
                .province(pp.getProvince())
                .city(pp.getCity())
                .district(pp.getDistrict())
                .longitude(pp.getLongitude())
                .latitude(pp.getLatitude())
                .workTime(pp.getWorkTime())
                .description(pp.getDescription())
                .isDefault(pp.getIsDefault())
                .sort(pp.getSort())
                .status(pp.getStatus())
                .createTime(pp.getCreateTime())
                .build();
    }
}