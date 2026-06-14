package com.unionbiz.service.user.service;

import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 前台用户中心服务层
 * <p>为H5用户端提供用户信息查询、更新等功能</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontUserService {

    private final UserMapper userMapper;
    private final CacheService cacheService;

    /**
     * 获取当前用户信息（带缓存）
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    public User getUserInfo(Long userId) {
        // 先查缓存
        User cached = cacheService.getCachedUser(userId, User.class);
        if (cached != null) {
            return cached;
        }

        // 查数据库
        User user = userMapper.selectById(userId);
        if (user == null || user.getDelFlag() == 1) {
            throw new BusinessException("用户不存在");
        }

        // 清除敏感信息
        user.setPassword(null);

        // 写入缓存
        cacheService.cacheUser(userId, user);
        return user;
    }

    /**
     * 更新用户信息（昵称、头像）
     *
     * @param userId   用户ID
     * @param nickname 昵称（可选）
     * @param avatar   头像（可选）
     */
    public void updateUserInfo(Long userId, String nickname, String avatar) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getDelFlag() == 1) {
            throw new BusinessException("用户不存在");
        }

        User update = new User();
        update.setId(userId);
        if (nickname != null && !nickname.isBlank()) {
            update.setNickname(nickname);
        }
        if (avatar != null && !avatar.isBlank()) {
            update.setAvatar(avatar);
        }
        userMapper.updateById(update);

        // 清除缓存
        cacheService.evictUser(userId);
        log.info("更新用户信息，userId: {}", userId);
    }
}