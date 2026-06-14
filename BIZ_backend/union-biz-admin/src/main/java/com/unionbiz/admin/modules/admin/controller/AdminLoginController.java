package com.unionbiz.admin.modules.admin.controller;

import com.unionbiz.admin.modules.admin.dto.AdminLoginDTO;
import com.unionbiz.admin.modules.admin.service.AdminAuthService;
import com.unionbiz.admin.modules.admin.vo.AdminInfoVO;
import com.unionbiz.admin.modules.admin.vo.AdminLoginVO;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员认证控制器
 * <p>提供管理员登录、登出、获取管理员信息等接口</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "管理员认证", description = "管理员登录、登出、获取管理员信息等接口")
public class AdminLoginController {

    private final AdminAuthService adminAuthService;

    /**
     * 管理员登录
     * <p>校验用户名密码，返回 JWT Token</p>
     *
     * @param loginDTO 登录请求参数（用户名、密码）
     * @param request  HTTP 请求（用于获取登录IP）
     * @return 登录响应（包含 Token 和管理员基本信息）
     */
    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "校验用户名密码，返回 JWT Token")
    public R<AdminLoginVO> login(@Valid @RequestBody AdminLoginDTO loginDTO,
                                 HttpServletRequest request) {
        // 获取登录IP
        String loginIp = getClientIp(request);

        // 调用登录服务
        AdminLoginVO loginVO = adminAuthService.login(loginDTO, loginIp);

        return R.ok("登录成功", loginVO);
    }

    /**
     * 管理员登出
     * <p>清除 SecurityContext 中的认证信息</p>
     *
     * @return 操作结果
     */
    @PostMapping("/logout")
    @Operation(summary = "管理员登出", description = "清除 SecurityContext 中的认证信息")
    public R<Void> logout() {
        // 清除 SecurityContext
        SecurityContextHolder.clearContext();

        // 调用登出服务（可选：实现 Token 黑名单）
        adminAuthService.logout(null);

        return R.ok();
    }

    /**
     * 获取当前登录管理员信息
     * <p>包含管理员基本信息、角色信息和权限列表</p>
     *
     * @return 管理员信息（含角色、权限）
     */
    @GetMapping("/info")
    @Operation(summary = "获取管理员信息", description = "获取当前登录管理员信息（含角色、权限）")
    public R<AdminInfoVO> getAdminInfo() {
        // 从 SecurityContext 获取当前用户ID
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // 调用服务获取管理员信息
        AdminInfoVO adminInfo = adminAuthService.getAdminInfo(userId);

        return R.ok(adminInfo);
    }

    /**
     * 获取客户端真实IP地址
     *
     * @param request HTTP 请求
     * @return IP 地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，取第一个非 unknown 的IP
        if (ip != null && ip.contains(",")) {
            String[] ips = ip.split(",");
            for (String s : ips) {
                if (!"unknown".equalsIgnoreCase(s.trim())) {
                    ip = s.trim();
                    break;
                }
            }
        }
        return ip;
    }
}
