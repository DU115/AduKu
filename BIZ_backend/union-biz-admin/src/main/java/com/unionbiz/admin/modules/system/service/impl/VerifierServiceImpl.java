package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.system.dto.VerifierDTO;
import com.unionbiz.admin.modules.system.service.VerifierService;
import com.unionbiz.admin.modules.system.vo.VerifierVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.PickupPoint;
import com.unionbiz.service.system.entity.Verifier;
import com.unionbiz.service.system.entity.VerifyOrder;
import com.unionbiz.service.system.mapper.PickupPointMapper;
import com.unionbiz.service.system.mapper.VerifierMapper;
import com.unionbiz.service.system.mapper.VerifyOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 核销员管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerifierServiceImpl implements VerifierService {

    private final VerifierMapper verifierMapper;
    private final PickupPointMapper pickupPointMapper;
    private final VerifyOrderMapper verifyOrderMapper;

    @Override
    public R<List<VerifierVO>> listVerifiers(PageParam pageParam, String name, Long pickupPointId, Integer status) {
        LambdaQueryWrapper<Verifier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), Verifier::getName, name);
        wrapper.eq(pickupPointId != null, Verifier::getPickupPointId, pickupPointId);
        wrapper.eq(status != null, Verifier::getStatus, status);
        wrapper.eq(Verifier::getDelFlag, 0);
        wrapper.orderByDesc(Verifier::getCreateTime);

        Page<Verifier> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Verifier> result = verifierMapper.selectPage(page, wrapper);

        List<VerifierVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public VerifierVO getVerifierById(Long id) {
        Verifier verifier = verifierMapper.selectById(id);
        if (verifier == null || verifier.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "核销员不存在");
        }
        return convertToVO(verifier);
    }

    @Override
    public List<VerifierVO> listAllEnabled(Long pickupPointId) {
        LambdaQueryWrapper<Verifier> wrapper = new LambdaQueryWrapper<Verifier>()
                .eq(Verifier::getStatus, 1)
                .eq(Verifier::getDelFlag, 0)
                .eq(pickupPointId != null, Verifier::getPickupPointId, pickupPointId)
                .orderByDesc(Verifier::getCreateTime);
        List<Verifier> list = verifierMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createVerifier(VerifierDTO dto) {
        // 验证提货点是否存在
        if (dto.getPickupPointId() != null) {
            PickupPoint pickupPoint = pickupPointMapper.selectById(dto.getPickupPointId());
            if (pickupPoint == null || pickupPoint.getDelFlag() == 1) {
                throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "所属提货点不存在");
            }
        }

        Verifier verifier = new Verifier();
        verifier.setName(dto.getName());
        verifier.setPhone(dto.getPhone());
        verifier.setAvatar(dto.getAvatar());
        verifier.setPickupPointId(dto.getPickupPointId());
        verifier.setAdminId(dto.getAdminId());
        verifier.setVerifyCount(0);
        verifier.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        verifier.setDelFlag(0);
        verifierMapper.insert(verifier);

        log.info("创建核销员成功，核销员ID: {}, 姓名: {}", verifier.getId(), verifier.getName());
        return verifier.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVerifier(Long id, VerifierDTO dto) {
        Verifier verifier = verifierMapper.selectById(id);
        if (verifier == null || verifier.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "核销员不存在");
        }

        // 验证提货点是否存在
        if (dto.getPickupPointId() != null) {
            PickupPoint pickupPoint = pickupPointMapper.selectById(dto.getPickupPointId());
            if (pickupPoint == null || pickupPoint.getDelFlag() == 1) {
                throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "所属提货点不存在");
            }
        }

        verifier.setName(dto.getName());
        verifier.setPhone(dto.getPhone());
        verifier.setAvatar(dto.getAvatar());
        verifier.setPickupPointId(dto.getPickupPointId());
        verifier.setAdminId(dto.getAdminId());
        verifier.setStatus(dto.getStatus());
        verifierMapper.updateById(verifier);

        log.info("更新核销员成功，核销员ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVerifier(Long id) {
        Verifier verifier = verifierMapper.selectById(id);
        if (verifier == null || verifier.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "核销员不存在");
        }
        // 检查是否有待核销的订单
        long pendingCount = verifyOrderMapper.selectCount(
                new LambdaQueryWrapper<VerifyOrder>()
                        .eq(VerifyOrder::getVerifierId, id)
                        .eq(VerifyOrder::getStatus, 0));
        if (pendingCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该核销员存在待核销订单，无法删除");
        }

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        verifierMapper.deleteById(id);
        log.info("删除核销员成功，核销员ID: {}", id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Verifier verifier = verifierMapper.selectById(id);
        if (verifier == null || verifier.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "核销员不存在");
        }
        verifier.setStatus(status);
        verifierMapper.updateById(verifier);
        log.info("修改核销员状态，核销员ID: {}, 状态: {}", id, status);
    }

    /**
     * 实体转VO
     */
    private VerifierVO convertToVO(Verifier verifier) {
        VerifierVO vo = VerifierVO.builder()
                .id(verifier.getId())
                .name(verifier.getName())
                .phone(verifier.getPhone())
                .avatar(verifier.getAvatar())
                .pickupPointId(verifier.getPickupPointId())
                .adminId(verifier.getAdminId())
                .verifyCount(verifier.getVerifyCount())
                .status(verifier.getStatus())
                .createTime(verifier.getCreateTime())
                .build();

        // 查询提货点名称
        if (verifier.getPickupPointId() != null) {
            PickupPoint pickupPoint = pickupPointMapper.selectById(verifier.getPickupPointId());
            if (pickupPoint != null) {
                vo.setPickupPointName(pickupPoint.getName());
            }
        }
        return vo;
    }
}