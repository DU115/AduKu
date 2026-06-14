package com.unionbiz.admin.modules.user.service;

import com.unionbiz.admin.modules.user.dto.UserGroupDTO;
import com.unionbiz.admin.modules.user.vo.UserGroupVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 用户分组服务接口
 *
 * @author UnionBiz Team
 */
public interface UserGroupService {

    /**
     * 分页查询用户分组列表
     *
     * @param pageParam 分页参数
     * @param name      分组名称（可选）
     * @param isShow    显示状态（可选）
     * @return 分组列表
     */
    R<List<UserGroupVO>> listGroups(PageParam pageParam, String name, Integer isShow);

    /**
     * 根据ID查询分组详情
     *
     * @param id 分组ID
     * @return 分组详情
     */
    UserGroupVO getGroupById(Long id);

    /**
     * 创建分组
     *
     * @param dto 分组信息
     * @return 分组ID
     */
    Long createGroup(UserGroupDTO dto);

    /**
     * 更新分组
     *
     * @param id  分组ID
     * @param dto 分组信息
     */
    void updateGroup(Long id, UserGroupDTO dto);

    /**
     * 删除分组
     *
     * @param id 分组ID
     */
    void deleteGroup(Long id);
}
