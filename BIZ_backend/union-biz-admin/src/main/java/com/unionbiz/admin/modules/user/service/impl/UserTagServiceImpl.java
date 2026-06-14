package com.unionbiz.admin.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.user.dto.UserTagDTO;
import com.unionbiz.admin.modules.user.service.UserTagService;
import com.unionbiz.admin.modules.user.vo.UserTagVO;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.UserTag;
import com.unionbiz.service.user.entity.UserTagRelation;
import com.unionbiz.service.user.mapper.UserTagMapper;
import com.unionbiz.service.user.mapper.UserTagRelationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户标签服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserTagServiceImpl implements UserTagService {

    private final UserTagMapper userTagMapper;
    private final UserTagRelationMapper userTagRelationMapper;

    @Override
    public R<List<UserTagVO>> listTags(String name) {
        LambdaQueryWrapper<UserTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), UserTag::getName, name);
        wrapper.eq(UserTag::getDelFlag, 0);
        wrapper.orderByDesc(UserTag::getCreateTime);

        List<UserTag> tags = userTagMapper.selectList(wrapper);
        List<UserTagVO> voList = tags.stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public UserTagVO getTagById(Long id) {
        UserTag tag = userTagMapper.selectById(id);
        if (tag == null || tag.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户标签不存在");
        }
        return convertToVO(tag);
    }

    @Override
    public Long createTag(UserTagDTO dto) {
        UserTag tag = new UserTag();
        tag.setName(dto.getName());
        tag.setDelFlag(0);
        userTagMapper.insert(tag);

        log.info("创建用户标签成功，标签ID: {}, 标签名称: {}", tag.getId(), tag.getName());
        return tag.getId();
    }

    @Override
    public void updateTag(Long id, UserTagDTO dto) {
        UserTag tag = userTagMapper.selectById(id);
        if (tag == null || tag.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户标签不存在");
        }

        tag.setName(dto.getName());
        userTagMapper.updateById(tag);
        log.info("更新用户标签成功，标签ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Long id) {
        UserTag tag = userTagMapper.selectById(id);
        if (tag == null || tag.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户标签不存在");
        }

        // 删除标签关联关系
        userTagRelationMapper.delete(
                new LambdaQueryWrapper<UserTagRelation>().eq(UserTagRelation::getTagId, id));

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        userTagMapper.deleteById(id);
        log.info("删除用户标签成功，标签ID: {}", id);
    }

    private UserTagVO convertToVO(UserTag tag) {
        UserTagVO vo = UserTagVO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .createTime(tag.getCreateTime())
                .build();

        // 查询关联用户数
        long userCount = userTagRelationMapper.selectCount(
                new LambdaQueryWrapper<UserTagRelation>().eq(UserTagRelation::getTagId, tag.getId()));
        vo.setUserCount(userCount);

        return vo;
    }
}
