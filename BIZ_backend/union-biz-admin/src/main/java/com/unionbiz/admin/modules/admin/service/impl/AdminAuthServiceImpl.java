package com.unionbiz.admin.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.admin.dto.AdminLoginDTO;
import com.unionbiz.admin.modules.admin.service.AdminAuthService;
import com.unionbiz.admin.modules.admin.vo.AdminInfoVO;
import com.unionbiz.admin.modules.admin.vo.AdminLoginVO;
import com.unionbiz.admin.security.JwtUtil;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.common.utils.SecurityUtils;
import com.unionbiz.service.system.entity.SysAdmin;
import com.unionbiz.service.system.entity.SysMenu;
import com.unionbiz.service.system.entity.SysRole;
import com.unionbiz.service.system.entity.SysRoleMenu;
import com.unionbiz.service.system.mapper.SysAdminMapper;
import com.unionbiz.service.system.mapper.SysMenuMapper;
import com.unionbiz.service.system.mapper.SysRoleMapper;
import com.unionbiz.service.system.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理员认证服务实现类
 * <p>提供管理员登录、登出、获取管理员信息等功能</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final SysAdminMapper sysAdminMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final JwtUtil jwtUtil;

    /**
     * 管理员登录
     * <p>校验用户名密码，生成 JWT Token</p>
     *
     * @param loginDTO 登录请求参数（用户名、密码）
     * @param loginIp  登录IP地址
     * @return 登录响应（包含 Token 和管理员基本信息）
     */
    @Override
    public AdminLoginVO login(AdminLoginDTO loginDTO, String loginIp) {
        log.info("管理员登录，用户名: {}", loginDTO.getUsername());

        // 1. 根据用户名查询管理员
        SysAdmin admin = sysAdminMapper.selectOne(
                new LambdaQueryWrapper<SysAdmin>()
                        .eq(SysAdmin::getUsername, loginDTO.getUsername())
        );

        // 2. 管理员不存在
        if (admin == null) {
            log.warn("登录失败，用户名不存在: {}", loginDTO.getUsername());
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 3. 校验密码（BCrypt）
        if (!SecurityUtils.matchesPassword(loginDTO.getPassword(), admin.getPassword())) {
            log.warn("登录失败，密码错误，用户名: {}", loginDTO.getUsername());
            throw new BusinessException(ResultCodeEnum.USER_PASSWORD_ERROR);
        }

        // 4. 检查账号状态（0-禁用，1-正常）
        if (admin.getStatus() == null || admin.getStatus() == 0) {
            log.warn("登录失败，账号已禁用，用户名: {}", loginDTO.getUsername());
            throw new BusinessException(ResultCodeEnum.USER_DISABLED);
        }

        // 5. 查询角色信息
        SysRole role = null;
        if (admin.getRoleId() != null) {
            role = sysRoleMapper.selectById(admin.getRoleId());
        }
        String roleCode = role != null ? role.getCode() : "admin";

        // 6. 生成 JWT Token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), roleCode);

        // 7. 更新登录IP和登录时间
        SysAdmin updateAdmin = new SysAdmin();
        updateAdmin.setId(admin.getId());
        updateAdmin.setLastLoginIp(loginIp);
        updateAdmin.setLastLoginTime(LocalDateTime.now());
        sysAdminMapper.updateById(updateAdmin);

        log.info("登录成功，用户ID: {}, 用户名: {}", admin.getId(), admin.getUsername());

        // 8. 构建返回结果
        return AdminLoginVO.builder()
                .token(token)
                .userId(admin.getId())
                .username(admin.getUsername())
                .nickname(admin.getRealName())
                .avatar(admin.getAvatar())
                .roleKey(roleCode)
                .build();
    }

    /**
     * 管理员登出
     * <p>JWT 无状态模式下，登出操作可选实现 Token 黑名单</p>
     *
     * @param token JWT Token
     */
    @Override
    public void logout(String token) {
        // JWT 无状态模式，客户端删除 Token 即可
        // 如需服务端失效 Token，可将 Token 加入 Redis 黑名单
        // TODO: 可选实现 Token 黑名单机制
        log.info("管理员登出");
    }

    /**
     * 获取当前登录管理员信息
     * <p>包含管理员基本信息、角色信息和权限列表</p>
     *
     * @param userId 管理员ID
     * @return 管理员信息（含角色、权限）
     */
    @Override
    public AdminInfoVO getAdminInfo(Long userId) {
        log.info("获取管理员信息，用户ID: {}", userId);

        // 1. 查询管理员信息
        SysAdmin admin = sysAdminMapper.selectById(userId);
        if (admin == null) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 2. 查询角色信息
        SysRole role = null;
        if (admin.getRoleId() != null) {
            role = sysRoleMapper.selectById(admin.getRoleId());
        }

        // 3. 查询权限列表
        List<String> permissions = new ArrayList<>();
        if (role != null) {
            // 超级管理员拥有所有权限
            if ("admin".equals(role.getCode())) {
                permissions.add("*:*:*");
            } else {
                // 查询角色关联的菜单权限
                List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
                        new LambdaQueryWrapper<SysRoleMenu>()
                                .eq(SysRoleMenu::getRoleId, role.getId())
                );

                if (roleMenus != null && !roleMenus.isEmpty()) {
                    List<Long> menuIds = roleMenus.stream()
                            .map(SysRoleMenu::getMenuId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());

                    if (!menuIds.isEmpty()) {
                        List<SysMenu> menus = sysMenuMapper.selectBatchIds(menuIds);
                        permissions = menus.stream()
                                .map(SysMenu::getPermission)
                                .filter(perm -> perm != null && !perm.isEmpty())
                                .collect(Collectors.toList());
                    }
                }
            }
        }

        // 4. 构建返回结果
        return AdminInfoVO.builder()
                .userId(admin.getId())
                .username(admin.getUsername())
                .nickname(admin.getRealName())
                .avatar(admin.getAvatar())
                .roleId(admin.getRoleId())
                .roleName(role != null ? role.getName() : null)
                .roleKey(role != null ? role.getCode() : null)
                .permissions(permissions)
                .build();
    }
}
