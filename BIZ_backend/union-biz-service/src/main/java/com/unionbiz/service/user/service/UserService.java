package com.unionbiz.service.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    /**
     * 分页查询用户列表
     *
     * @param pageParam 分页参数
     * @param phone     手机号（可选）
     * @param nickname  昵称模糊查询（可选）
     * @param status    状态（可选）
     * @param userType  用户来源（可选）
     * @param levelId   等级ID（可选）
     * @param groupId   分组ID（可选）
     * @return 分页结果
     */
    public Page<User> getUserPage(PageParam pageParam, String phone, String nickname,
                                   Integer status, String userType, Long levelId, Long groupId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (phone != null && !phone.isBlank()) {
            wrapper.eq(User::getPhone, phone);
        }
        if (nickname != null && !nickname.isBlank()) {
            wrapper.like(User::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (userType != null && !userType.isBlank()) {
            wrapper.eq(User::getUserType, userType);
        }
        if (levelId != null) {
            wrapper.eq(User::getLevelId, levelId);
        }
        if (groupId != null) {
            wrapper.eq(User::getGroupId, groupId);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 获取用户详情
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    public User getUserDetail(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /**
     * 修改用户信息
     *
     * @param user 用户信息
     */
    public void updateUser(User user) {
        if (user.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        updateById(user);
        log.info("修改用户成功，userId: {}", user.getId());
    }

    /**
     * 批量设置用户分组
     *
     * @param userIds 用户ID列表
     * @param groupId 分组ID
     */
    public void batchSetGroup(java.util.List<Long> userIds, Long groupId) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        for (Long userId : userIds) {
            User user = new User();
            user.setId(userId);
            user.setGroupId(groupId);
            updateById(user);
        }
        log.info("批量设置用户分组成功，userIds: {}, groupId: {}", userIds, groupId);
    }

    /**
     * 批量设置用户等级
     *
     * @param userIds 用户ID列表
     * @param levelId 等级ID
     */
    public void batchSetLevel(java.util.List<Long> userIds, Long levelId) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        for (Long userId : userIds) {
            User user = new User();
            user.setId(userId);
            user.setLevelId(levelId);
            updateById(user);
        }
        log.info("批量设置用户等级成功，userIds: {}, levelId: {}", userIds, levelId);
    }
}