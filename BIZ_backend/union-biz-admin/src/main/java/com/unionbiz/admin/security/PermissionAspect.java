package com.unionbiz.admin.security;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限校验切面
 * <p>拦截带有 @RequiresPermission 注解的方法，校验当前用户是否拥有所需权限</p>
 * <p>管理员（roleCode=admin）角色自动跳过校验</p>
 *
 * @author UnionBiz Team
 * @see RequiresPermission
 */
@Slf4j
@Aspect
@Component
public class PermissionAspect {

    /**
     * 管理员角色标识列表（拥有所有权限）
     */
    private static final Set<String> ADMIN_ROLES = Set.of("ROLE_admin", "ROLE_super_admin");

    /**
     * 环绕通知：拦截带有 @RequiresPermission 注解的方法
     *
     * @param joinPoint     连接点
     * @param requiresPermission 权限注解
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("@annotation(requiresPermission)")
    public Object doAround(ProceedingJoinPoint joinPoint, RequiresPermission requiresPermission) throws Throwable {
        // 1. 获取注解中的权限标识
        String requiredPermission = requiresPermission.value();
        String description = requiresPermission.description();

        // 2. 如果权限标识为空，直接放行
        if (requiredPermission == null || requiredPermission.trim().isEmpty()) {
            log.debug("权限标识为空，直接放行");
            return joinPoint.proceed();
        }

        // 3. 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 4. 未认证，抛出异常
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("用户未认证，无法访问需要权限的接口: {}", requiredPermission);
            throw new AccessDeniedException("用户未认证");
        }

        // 5. 获取用户角色列表
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        Set<String> userRoles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        log.debug("当前用户角色: {}, 所需权限: {}, 接口描述: {}", userRoles, requiredPermission, description);

        // 6. 管理员角色跳过校验（拥有所有权限）
        if (userRoles.stream().anyMatch(ADMIN_ROLES::contains)) {
            log.debug("管理员角色，跳过权限校验");
            return joinPoint.proceed();
        }

        // 7. 获取方法签名信息（用于日志记录）
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = method.getName();

        // 8. 校验用户是否拥有所需权限
        // 这里采用角色标识匹配的方式，实际项目中可根据需求改为数据库权限查询
        boolean hasPermission = checkPermission(userRoles, requiredPermission);

        if (!hasPermission) {
            log.warn("权限校验失败 - 用户角色: {}, 所需权限: {}, 接口: {}.{}()",
                    userRoles, requiredPermission, className, methodName);
            throw new AccessDeniedException("权限不足，无法访问该资源");
        }

        log.debug("权限校验通过 - 用户角色: {}, 所需权限: {}, 接口: {}.{}()",
                userRoles, requiredPermission, className, methodName);

        // 9. 权限校验通过，执行原方法
        return joinPoint.proceed();
    }

    /**
     * 校验用户是否拥有所需权限
     * <p>当前实现：基于角色标识匹配</p>
     * <p>可扩展：查询数据库获取用户权限列表进行匹配</p>
     *
     * @param userRoles        用户角色列表
     * @param requiredPermission 所需权限标识
     * @return true=拥有权限，false=无权限
     */
    private boolean checkPermission(Set<String> userRoles, String requiredPermission) {
        // 方案1：简单角色匹配（当前实现）
        // 将权限标识转换为角色格式进行匹配
        // 例如：product:list:view -> ROLE_product 或 ROLE_product_list_view
        String[] parts = requiredPermission.split(":");
        if (parts.length > 0) {
            String moduleRole = "ROLE_" + parts[0];
            if (userRoles.contains(moduleRole)) {
                return true;
            }
        }

        // 方案2：完整权限标识匹配
        String fullPermission = "ROLE_" + requiredPermission.replace(":", "_");
        if (userRoles.contains(fullPermission)) {
            return true;
        }

        // TODO 方案3：查询数据库获取用户权限列表（推荐生产环境使用）
        // Set<String> userPermissions = permissionService.getUserPermissions(userId);
        // return userPermissions.contains(requiredPermission);

        return false;
    }
}
