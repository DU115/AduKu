package com.unionbiz.admin.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unionbiz.common.dto.R;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * JWT 认证过滤器
 * <p>继承 OncePerRequestFilter，确保每个请求只执行一次过滤</p>
 * <p>从 Authorization 请求头提取 Token，验证合法性后注入 SecurityContext</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    private final ObjectMapper objectMapper;

    /**
     * 路径匹配器（支持 Ant 风格通配符）
     */
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /**
     * 白名单路径列表（无需认证即可访问）
     */
    /** 前台公开路径（无需认证，支持匿名访问） */
    private static final List<String> FRONT_PUBLIC_LIST = List.of(
            "/api/v1/front/auth/**",            // 前台登录/注册/验证码
            "/api/v1/front/product/list",       // 商品列表
            "/api/v1/front/product/*/comments", // 商品评论
            "/api/v1/front/product/category/tree" // 分类树
    );

    private static final List<String> WHITE_LIST = List.of(
            "/api/v1/admin/login",              // 管理员登录
            "/api/v1/admin/logout",             // 管理员退出
            "/swagger-ui.html",                 // Swagger UI
            "/swagger-ui/**",                   // Swagger UI 静态资源
            "/v3/api-docs/**",                  // OpenAPI 文档
            "/webjars/**",                      // WebJars 静态资源
            "/doc.html",                        // Knife4j 文档
            "/favicon.ico",                     // 网站图标
            "/error",                           // 错误页面
            "/uploads/**"                       // 上传的静态资源
    );

    /**
     * 执行过滤逻辑
     *
     * @param request     HTTP 请求
     * @param response    HTTP 响应
     * @param filterChain 过滤器链
     * @throws ServletException Servlet 异常
     * @throws IOException      IO 异常
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 获取请求路径
        String requestUri = request.getRequestURI();
        log.debug("JWT过滤器处理请求: {} {}", request.getMethod(), requestUri);

        // 2. 检查是否为白名单路径
        if (isWhiteListed(requestUri)) {
            log.debug("白名单路径，放行: {}", requestUri);
            filterChain.doFilter(request, response);
            return;
        }

        // 2.1 前台公开路径：可选认证（有Token就解析注入，没有就放行）
        if (isFrontPublicPath(requestUri)) {
            tryOptionalAuth(request);
            filterChain.doFilter(request, response);
            return;
        }

        // 3. 从请求头提取 Token
        String authorizationHeader = request.getHeader(JwtUtil.HEADER_NAME);
        String token = jwtUtil.extractToken(authorizationHeader);

        // 4. Token 不存在
        if (token == null) {
            log.warn("请求未携带 Token: {}", requestUri);
            writeUnauthorizedResponse(response, "未登录，请先登录");
            return;
        }

        // 5. 验证 Token 有效性
        if (!jwtUtil.validateToken(token)) {
            log.warn("Token 无效或已过期: {}", requestUri);
            writeUnauthorizedResponse(response, "Token已过期，请重新登录");
            return;
        }

        try {
            // 6. 解析 Token 获取用户信息
            Claims claims = jwtUtil.parseToken(token);
            Long userId = claims.get("userId", Long.class);
            String username = claims.get("username", String.class);
            String roleCode = claims.get("roleCode", String.class);

            // 7. 构建用户认证信息（将角色作为权限）
            List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + roleCode)
            );

            // 8. 创建认证令牌并注入 SecurityContext
            // 参数说明：principal=用户ID, credentials=Token, authorities=权限列表
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, token, authorities);

            // 9. 将认证信息存入 SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("Token 验证成功，用户ID: {}, 用户名: {}, 角色: {}", userId, username, roleCode);

            // 10. 将userId设置为请求属性，方便Controller通过@RequestAttribute获取
            request.setAttribute("userId", userId);

            // 11. 继续执行过滤器链
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Token 解析异常: {}", e.getMessage(), e);
            writeUnauthorizedResponse(response, "Token解析失败，请重新登录");
        }
    }

    /**
     * 判断请求路径是否在白名单中
     *
     * @param requestUri 请求路径
     * @return true=在白名单中，false=不在白名单中
     */
    private boolean isWhiteListed(String requestUri) {
        return WHITE_LIST.stream()
                .anyMatch(pattern -> PATH_MATCHER.match(pattern, requestUri));
    }

    /**
     * 前台公开路径可选认证：尝试解析Token并注入userId，失败则跳过
     *
     * @param request HTTP请求
     */
    private void tryOptionalAuth(HttpServletRequest request) {
        try {
            String authorizationHeader = request.getHeader(JwtUtil.HEADER_NAME);
            String token = jwtUtil.extractToken(authorizationHeader);
            if (token != null && jwtUtil.validateToken(token)) {
                Claims claims = jwtUtil.parseToken(token);
                Long userId = claims.get("userId", Long.class);
                String username = claims.get("username", String.class);
                String roleCode = claims.get("roleCode", String.class);

                List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + roleCode)
                );
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, token, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);

                // 设置请求属性
                request.setAttribute("userId", userId);
                log.debug("前台可选认证成功，用户ID: {}", userId);
            }
        } catch (Exception e) {
            log.debug("前台可选认证跳过（Token无效或未携带）: {}", e.getMessage());
        }
    }

    /**
     * 判断是否为前台公开路径
     *
     * @param requestUri 请求路径
     * @return true=前台公开路径
     */
    private boolean isFrontPublicPath(String requestUri) {
        return FRONT_PUBLIC_LIST.stream()
                .anyMatch(pattern -> PATH_MATCHER.match(pattern, requestUri));
    }

    /**
     * 输出 401 未认证的 JSON 响应
     *
     * @param response HTTP 响应对象
     * @param message  错误消息
     * @throws IOException IO 异常
     */
    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        R<Void> result = R.unauthorized();
        result.setMsg(message);

        response.getWriter().write(objectMapper.writeValueAsString(result));
        response.getWriter().flush();
    }
}
