package com.unionbiz.admin.modules.admin.service;

import com.unionbiz.admin.modules.admin.dto.AdminLoginDTO;
import com.unionbiz.admin.modules.admin.vo.AdminInfoVO;
import com.unionbiz.admin.modules.admin.vo.AdminLoginVO;

/**
 * 管理员认证服务接口
 * <p>提供管理员登录、登出、获取管理员信息等功能</p>
 *
 * @author UnionBiz Team
 */
public interface AdminAuthService {

    /**
     * 管理员登录
     * <p>校验用户名密码，生成 JWT Token</p>
     *
     * @param loginDTO 登录请求参数（用户名、密码）
     * @param loginIp  登录IP地址
     * @return 登录响应（包含 Token 和管理员基本信息）
     */
    AdminLoginVO login(AdminLoginDTO loginDTO, String loginIp);

    /**
     * 管理员登出
     * <p>JWT 无状态模式下，登出操作可选实现 Token 黑名单</p>
     *
     * @param token JWT Token
     */
    void logout(String token);

    /**
     * 获取当前登录管理员信息
     * <p>包含管理员基本信息、角色信息和权限列表</p>
     *
     * @param userId 管理员ID
     * @return 管理员信息（含角色、权限）
     */
    AdminInfoVO getAdminInfo(Long userId);
}
