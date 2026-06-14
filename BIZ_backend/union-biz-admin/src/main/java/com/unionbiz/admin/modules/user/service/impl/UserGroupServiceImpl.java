package com.unionbiz.admin.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.user.dto.UserGroupDTO;
import com.unionbiz.admin.modules.user.service.UserGroupService;
import com.unionbiz.admin.modules.user.vo.UserGroupVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.entity.UserGroup;
import com.unionbiz.service.user.mapper.UserGroupMapper;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户分组服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserGroupServiceImpl implements UserGroupService {

    private final UserGroupMapper userGroupMapper;
    private final UserMapper userMapper;

    @Override
    public R<List<UserGroupVO>> listGroups(PageParam pageParam, String name, Integer isShow) {
        LambdaQueryWrapper<UserGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), UserGroup::getName, name);
        wrapper.eq(isShow != null, UserGroup::getIsShow, isShow);
        wrapper.eq(UserGroup::getDelFlag, 0);
        wrapper.orderByAsc(UserGroup::getSort);

        Page<UserGroup> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<UserGroup> result = userGroupMapper.selectPage(page, wrapper);

        List<UserGroupVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public UserGroupVO getGroupById(Long id) {
        UserGroup group = userGroupMapper.selectById(id);
        if (group == null || group.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户分组不存在");
        }
        return convertToVO(group);
    }

    @Override
    public Long createGroup(UserGroupDTO dto) {
        UserGroup group = new UserGroup();
        group.setName(dto.getName());
        group.setDescription(dto.getDescription());
        group.setSort(dto.getSort() != null ? dto.getSort() : 0);
        group.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 1);
        group.setDelFlag(0);
        userGroupMapper.insert(group);

        log.info("创建用户分组成功，分组ID: {}, 分组名称: {}", group.getId(), group.getName());
        return group.getId();
    }

    @Override
    public void updateGroup(Long id, UserGroupDTO dto) {
        UserGroup group = userGroupMapper.selectById(id);
        if (group == null || group.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户分组不存在");
        }

        group.setName(dto.getName());
        group.setDescription(dto.getDescription());
        group.setSort(dto.getSort());
        group.setIsShow(dto.getIsShow());
        userGroupMapper.updateById(group);
        log.info("更新用户分组成功，分组ID: {}", id);
    }

    @Override
    public void deleteGroup(Long id) {
        UserGroup group = userGroupMapper.selectById(id);
        if (group == null || group.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户分组不存在");
        }

        // 检查分组下是否有用户
        long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getGroupId, id).eq(User::getDelFlag, 0));
        if (userCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该分组下存在用户，无法删除");
        }

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        userGroupMapper.deleteById(id);
        log.info("删除用户分组成功，分组ID: {}", id);
    }

    private UserGroupVO convertToVO(UserGroup group) {
        UserGroupVO vo = UserGroupVO.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .sort(group.getSort())
                .isShow(group.getIsShow())
                .createTime(group.getCreateTime())
                .build();

        // 查询分组用户数
        long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getGroupId, group.getId()).eq(User::getDelFlag, 0));
        vo.setUserCount(userCount);

        return vo;
    }
}
