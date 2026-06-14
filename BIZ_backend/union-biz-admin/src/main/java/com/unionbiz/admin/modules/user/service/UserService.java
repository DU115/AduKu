package com.unionbiz.admin.modules.user.service;

import com.unionbiz.admin.modules.user.dto.UserQueryDTO;
import com.unionbiz.admin.modules.user.dto.UserUpdateDTO;
import com.unionbiz.admin.modules.user.vo.UserVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 用户管理服务接口
 *
 * @author UnionBiz Team
 */
public interface UserService {

    /**
     * 分页查询用户列表
     *
     * @param queryDTO 查询条件
     * @return 用户列表
     */
    R<List<UserVO>> listUsers(UserQueryDTO queryDTO);

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详情
     */
    UserVO getUserById(Long id);

    /**
     * 更新用户信息
     *
     * @param id        用户ID
     * @param updateDTO 更新信息
     */
    void updateUser(Long id, UserUpdateDTO updateDTO);

    /**
     * 修改用户状态
     *
     * @param id     用户ID
     * @param status 状态
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 批量设置用户分组
     *
     * @param userIds 用户ID列表
     * @param groupId 分组ID
     */
    void batchSetGroup(List<Long> userIds, Long groupId);

    /**
     * 批量设置用户标签
     *
     * @param userIds 用户ID列表
     * @param tagIds  标签ID列表
     */
    void batchSetTags(List<Long> userIds, List<Long> tagIds);

    /**
     * 批量设置用户等级
     *
     * @param userIds 用户ID列表
     * @param levelId 等级ID
     */
    void batchSetLevel(List<Long> userIds, Long levelId);
}
