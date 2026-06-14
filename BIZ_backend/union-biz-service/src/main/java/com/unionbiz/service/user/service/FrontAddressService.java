package com.unionbiz.service.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.UserAddress;
import com.unionbiz.service.user.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 前台收货地址服务层
 * <p>为H5用户端提供收货地址CRUD功能</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontAddressService {

    private final UserAddressMapper userAddressMapper;

    /**
     * 获取用户收货地址列表
     *
     * @param userId 用户ID
     * @return 地址列表
     */
    public List<UserAddress> getAddressList(Long userId) {
        return userAddressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getUpdateTime));
    }

    /**
     * 获取收货地址详情
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 地址信息
     */
    public UserAddress getAddressDetail(Long userId, Long addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null || address.getDelFlag() == 1) {
            throw new BusinessException("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该地址");
        }
        return address;
    }

    /**
     * 新增收货地址
     *
     * @param userId  用户ID
     * @param address 地址信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(Long userId, UserAddress address) {
        address.setId(null);
        address.setUserId(userId);

        // 如果设为默认地址，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }

        // 如果是第一个地址，自动设为默认
        long count = userAddressMapper.selectCount(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId));
        if (count == 0) {
            address.setIsDefault(1);
        }

        // 如果没有设置默认且不是第一个，设为非默认
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }

        userAddressMapper.insert(address);
        log.info("新增收货地址，userId: {}, addressId: {}", userId, address.getId());
    }

    /**
     * 编辑收货地址
     *
     * @param userId  用户ID
     * @param address 地址信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, UserAddress address) {
        if (address.getId() == null) {
            throw new BusinessException("地址ID不能为空");
        }
        UserAddress existing = getAddressDetail(userId, address.getId());

        // 如果设为默认地址，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }

        address.setUserId(userId);
        userAddressMapper.updateById(address);
        log.info("编辑收货地址，userId: {}, addressId: {}", userId, address.getId());
    }

    /**
     * 删除收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress address = getAddressDetail(userId, addressId);
        userAddressMapper.deleteById(addressId);
        log.info("删除收货地址，userId: {}, addressId: {}", userId, addressId);
    }

    /**
     * 设为默认地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        // 验证地址存在且属于当前用户
        getAddressDetail(userId, addressId);

        // 清除其他默认
        clearDefaultAddress(userId);

        // 设置为默认
        UserAddress update = new UserAddress();
        update.setId(addressId);
        update.setIsDefault(1);
        userAddressMapper.updateById(update);
        log.info("设置默认地址，userId: {}, addressId: {}", userId, addressId);
    }

    /**
     * 清除用户的默认地址标记
     *
     * @param userId 用户ID
     */
    private void clearDefaultAddress(Long userId) {
        userAddressMapper.update(null,
                new LambdaUpdateWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
                        .set(UserAddress::getIsDefault, 0));
    }
}