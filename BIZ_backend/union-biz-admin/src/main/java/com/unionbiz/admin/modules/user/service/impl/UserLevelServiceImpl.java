package com.unionbiz.admin.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.user.dto.UserLevelDTO;
import com.unionbiz.admin.modules.user.service.UserLevelService;
import com.unionbiz.admin.modules.user.vo.UserLevelVO;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.entity.UserLevel;
import com.unionbiz.service.user.mapper.UserLevelMapper;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户等级服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserLevelServiceImpl implements UserLevelService {

    private final UserLevelMapper userLevelMapper;
    private final UserMapper userMapper;

    @Override
    public R<List<UserLevelVO>> listLevels(String name, Integer isShow) {
        LambdaQueryWrapper<UserLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), UserLevel::getName, name);
        wrapper.eq(isShow != null, UserLevel::getIsShow, isShow);
        wrapper.eq(UserLevel::getDelFlag, 0);
        wrapper.orderByAsc(UserLevel::getSort);

        List<UserLevel> levels = userLevelMapper.selectList(wrapper);
        List<UserLevelVO> voList = levels.stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public UserLevelVO getLevelById(Long id) {
        UserLevel level = userLevelMapper.selectById(id);
        if (level == null || level.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户等级不存在");
        }
        return convertToVO(level);
    }

    @Override
    public Long createLevel(UserLevelDTO dto) {
        UserLevel level = new UserLevel();
        level.setName(dto.getName());
        level.setIcon(dto.getIcon());
        level.setExperience(dto.getExperience());
        level.setDiscount(dto.getDiscount());
        level.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 1);
        level.setSort(dto.getSort() != null ? dto.getSort() : 0);
        level.setDelFlag(0);
        userLevelMapper.insert(level);

        log.info("创建用户等级成功，等级ID: {}, 等级名称: {}", level.getId(), level.getName());
        return level.getId();
    }

    @Override
    public void updateLevel(Long id, UserLevelDTO dto) {
        UserLevel level = userLevelMapper.selectById(id);
        if (level == null || level.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户等级不存在");
        }

        level.setName(dto.getName());
        level.setIcon(dto.getIcon());
        level.setExperience(dto.getExperience());
        level.setDiscount(dto.getDiscount());
        level.setIsShow(dto.getIsShow());
        level.setSort(dto.getSort());
        userLevelMapper.updateById(level);
        log.info("更新用户等级成功，等级ID: {}", id);
    }

    @Override
    public void deleteLevel(Long id) {
        UserLevel level = userLevelMapper.selectById(id);
        if (level == null || level.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "用户等级不存在");
        }

        // 检查等级下是否有用户
        long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getLevelId, id).eq(User::getDelFlag, 0));
        if (userCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该等级下存在用户，无法删除");
        }

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        userLevelMapper.deleteById(id);
        log.info("删除用户等级成功，等级ID: {}", id);
    }

    private UserLevelVO convertToVO(UserLevel level) {
        UserLevelVO vo = UserLevelVO.builder()
                .id(level.getId())
                .name(level.getName())
                .icon(level.getIcon())
                .experience(level.getExperience())
                .discount(level.getDiscount())
                .isShow(level.getIsShow())
                .sort(level.getSort())
                .createTime(level.getCreateTime())
                .build();

        // 查询等级用户数
        long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getLevelId, level.getId()).eq(User::getDelFlag, 0));
        vo.setUserCount(userCount);

        return vo;
    }
}
