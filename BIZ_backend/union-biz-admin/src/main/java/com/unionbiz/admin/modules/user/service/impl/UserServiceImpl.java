package com.unionbiz.admin.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.user.dto.UserQueryDTO;
import com.unionbiz.admin.modules.user.dto.UserUpdateDTO;
import com.unionbiz.admin.modules.user.service.UserService;
import com.unionbiz.admin.modules.user.vo.UserVO;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.entity.UserLevel;
import com.unionbiz.service.user.entity.UserTag;
import com.unionbiz.service.user.entity.UserTagRelation;
import com.unionbiz.service.user.mapper.UserLevelMapper;
import com.unionbiz.service.user.mapper.UserMapper;
import com.unionbiz.service.user.mapper.UserTagMapper;
import com.unionbiz.service.user.mapper.UserTagRelationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserLevelMapper userLevelMapper;
    private final UserTagMapper userTagMapper;
    private final UserTagRelationMapper userTagRelationMapper;

    @Override
    public R<List<UserVO>> listUsers(UserQueryDTO queryDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(queryDTO.getPhone() != null, User::getPhone, queryDTO.getPhone());
        wrapper.like(queryDTO.getNickname() != null, User::getNickname, queryDTO.getNickname());
        wrapper.eq(queryDTO.getStatus() != null, User::getStatus, queryDTO.getStatus());
        wrapper.eq(queryDTO.getGroupId() != null, User::getGroupId, queryDTO.getGroupId());
        wrapper.eq(queryDTO.getLevelId() != null, User::getLevelId, queryDTO.getLevelId());
        wrapper.eq(queryDTO.getUserType() != null, User::getUserType, queryDTO.getUserType());
        wrapper.eq(User::getDelFlag, 0);
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<User> result = userMapper.selectPage(page, wrapper);

        List<UserVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null || user.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }
        return convertToVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserUpdateDTO updateDTO) {
        User user = userMapper.selectById(id);
        if (user == null || user.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        user.setNickname(updateDTO.getNickname());
        user.setAvatar(updateDTO.getAvatar());
        user.setLevelId(updateDTO.getLevelId());
        user.setGroupId(updateDTO.getGroupId());
        user.setStatus(updateDTO.getStatus());
        userMapper.updateById(user);

        // 更新用户标签
        if (updateDTO.getTagIds() != null) {
            // 删除旧标签
            userTagRelationMapper.delete(
                    new LambdaQueryWrapper<UserTagRelation>().eq(UserTagRelation::getUserId, id));
            // 添加新标签
            for (Long tagId : updateDTO.getTagIds()) {
                UserTagRelation relation = new UserTagRelation();
                relation.setUserId(id);
                relation.setTagId(tagId);
                userTagRelationMapper.insert(relation);
            }
        }
        log.info("更新用户信息成功，用户ID: {}", id);
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null || user.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("修改用户状态成功，用户ID: {}, 状态: {}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSetGroup(List<Long> userIds, Long groupId) {
        for (Long userId : userIds) {
            User user = userMapper.selectById(userId);
            if (user != null && user.getDelFlag() == 0) {
                user.setGroupId(groupId);
                userMapper.updateById(user);
            }
        }
        log.info("批量设置用户分组成功，用户IDs: {}, 分组ID: {}", userIds, groupId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSetTags(List<Long> userIds, List<Long> tagIds) {
        for (Long userId : userIds) {
            // 删除旧标签
            userTagRelationMapper.delete(
                    new LambdaQueryWrapper<UserTagRelation>().eq(UserTagRelation::getUserId, userId));
            // 添加新标签
            for (Long tagId : tagIds) {
                UserTagRelation relation = new UserTagRelation();
                relation.setUserId(userId);
                relation.setTagId(tagId);
                userTagRelationMapper.insert(relation);
            }
        }
        log.info("批量设置用户标签成功，用户IDs: {}, 标签IDs: {}", userIds, tagIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSetLevel(List<Long> userIds, Long levelId) {
        for (Long userId : userIds) {
            User user = userMapper.selectById(userId);
            if (user != null && user.getDelFlag() == 0) {
                user.setLevelId(levelId);
                userMapper.updateById(user);
            }
        }
        log.info("批量设置用户等级成功，用户IDs: {}, 等级ID: {}", userIds, levelId);
    }

    /**
     * 实体转VO
     */
    private UserVO convertToVO(User user) {
        UserVO vo = UserVO.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .balance(user.getBalance())
                .integral(user.getIntegral())
                .levelId(user.getLevelId())
                .groupId(user.getGroupId())
                .spreadUid(user.getSpreadUid())
                .userType(user.getUserType())
                .status(user.getStatus())
                .createTime(user.getCreateTime())
                .build();

        // 查询等级名称
        if (user.getLevelId() != null) {
            UserLevel level = userLevelMapper.selectById(user.getLevelId());
            if (level != null) {
                vo.setLevelName(level.getName());
            }
        }

        // 查询用户标签
        List<UserTagRelation> relations = userTagRelationMapper.selectList(
                new LambdaQueryWrapper<UserTagRelation>().eq(UserTagRelation::getUserId, user.getId()));
        if (!relations.isEmpty()) {
            List<Long> tagIds = relations.stream().map(UserTagRelation::getTagId).collect(Collectors.toList());
            List<UserTag> tags = userTagMapper.selectBatchIds(tagIds);
            vo.setTagNames(tags.stream().map(UserTag::getName).collect(Collectors.toList()));
        } else {
            vo.setTagNames(Collections.emptyList());
        }

        return vo;
    }
}
