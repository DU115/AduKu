package com.unionbiz.admin.modules.system.service;

import com.unionbiz.admin.modules.system.dto.SysAdminDTO;
import com.unionbiz.admin.modules.system.vo.SysAdminVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 管理员管理服务接口
 *
 * @author UnionBiz Team
 */
public interface SysAdminService {

    /**
     * 分页查询管理员列表
     *
     * @param pageParam 分页参数
     * @param username  用户名（可选）
     * @param status    状态（可选）
     * @return 管理员列表
     */
    R<List<SysAdminVO>> listAdmins(PageParam pageParam, String username, Integer status);

    /**
     * 根据ID查询管理员详情
     *
     * @param id 管理员ID
     * @return 管理员详情
     */
    SysAdminVO getAdminById(Long id);

    /**
     * 创建管理员
     *
     * @param dto 管理员信息
     * @return 管理员ID
     */
    Long createAdmin(SysAdminDTO dto);

    /**
     * 更新管理员
     *
     * @param id  管理员ID
     * @param dto 管理员信息
     */
    void updateAdmin(Long id, SysAdminDTO dto);

    /**
     * 删除管理员
     *
     * @param id 管理员ID
     */
    void deleteAdmin(Long id);

    /**
     * 修改管理员状态
     *
     * @param id     管理员ID
     * @param status 状态
     */
    void updateAdminStatus(Long id, Integer status);

    /**
     * 重置管理员密码
     *
     * @param id       管理员ID
     * @param password 新密码
     */
    void resetPassword(Long id, String password);
}
