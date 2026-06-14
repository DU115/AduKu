package com.unionbiz.admin.modules.user.service;

import com.unionbiz.admin.modules.user.dto.UserLevelDTO;
import com.unionbiz.admin.modules.user.vo.UserLevelVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 用户等级服务接口
 *
 * @author UnionBiz Team
 */
public interface UserLevelService {

    /**
     * 查询用户等级列表
     *
     * @param name   等级名称（可选）
     * @param isShow 显示状态（可选）
     * @return 等级列表
     */
    R<List<UserLevelVO>> listLevels(String name, Integer isShow);

    /**
     * 根据ID查询等级详情
     *
     * @param id 等级ID
     * @return 等级详情
     */
    UserLevelVO getLevelById(Long id);

    /**
     * 创建等级
     *
     * @param dto 等级信息
     * @return 等级ID
     */
    Long createLevel(UserLevelDTO dto);

    /**
     * 更新等级
     *
     * @param id  等级ID
     * @param dto 等级信息
     */
    void updateLevel(Long id, UserLevelDTO dto);

    /**
     * 删除等级
     *
     * @param id 等级ID
     */
    void deleteLevel(Long id);
}
