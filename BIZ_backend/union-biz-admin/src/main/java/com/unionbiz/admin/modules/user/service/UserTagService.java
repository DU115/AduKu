package com.unionbiz.admin.modules.user.service;

import com.unionbiz.admin.modules.user.dto.UserTagDTO;
import com.unionbiz.admin.modules.user.vo.UserTagVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 用户标签服务接口
 *
 * @author UnionBiz Team
 */
public interface UserTagService {

    /**
     * 查询用户标签列表
     *
     * @param name 标签名称（可选）
     * @return 标签列表
     */
    R<List<UserTagVO>> listTags(String name);

    /**
     * 根据ID查询标签详情
     *
     * @param id 标签ID
     * @return 标签详情
     */
    UserTagVO getTagById(Long id);

    /**
     * 创建标签
     *
     * @param dto 标签信息
     * @return 标签ID
     */
    Long createTag(UserTagDTO dto);

    /**
     * 更新标签
     *
     * @param id  标签ID
     * @param dto 标签信息
     */
    void updateTag(Long id, UserTagDTO dto);

    /**
     * 删除标签
     *
     * @param id 标签ID
     */
    void deleteTag(Long id);
}
