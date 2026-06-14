package com.unionbiz.admin.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unionbiz.common.dto.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Spring Security 6 配置类
 * <p>使用 Jakarta EE 命名空间，适配 Spring Boot 3.2+</p>
 * <p>配置 JWT 认证、CORS 跨域、Session 策略、权限规则等</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // 启用方法级别权限校验（支持 @RequiresPermission 注解）
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    private final ObjectMapper objectMapper;

    /**
     * 白名单路径（无需认证）
     */
    private static final String[] WHITE_LIST = {
            "/api/v1/admin/login",
            "/api/v1/admin/logout",
            "/api/v1/front/auth/**",
            "/api/v1/front/product/list",
            "/api/v1/front/product/*/comments",
            "/api/v1/front/product/category/tree",
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/webjars/**",
            "/doc.html",
            "/favicon.ico",
            "/error",
            "/uploads/**"
    };

    /**
     * 密码编码器（BCrypt 强哈希）
     *
     * @return PasswordEncoder 实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器
     *
     * @param authenticationConfiguration 认证配置
     * @return AuthenticationManager 实例
     * @throws Exception 配置异常
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * 安全过滤器链配置
     *
     * @param http HttpSecurity 对象
     * @return SecurityFilterChain 实例
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // ==================== 1. 禁用 CSRF（前后端分离场景不需要） ====================
                .csrf(AbstractHttpConfigurer::disable)

                // ==================== 2. 配置 CORS 跨域 ====================
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // ==================== 3. 配置 Session 策略为无状态 ====================
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // ==================== 4. 配置请求路径权限规则 ====================
                .authorizeHttpRequests(auth -> auth
                        // 白名单路径放行
                        .requestMatchers(WHITE_LIST).permitAll()
                        // OPTIONS 预检请求放行
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 其余所有请求需要认证
                        .anyRequest().authenticated()
                )

                // ==================== 5. 配置异常处理 ====================
                .exceptionHandling(exception -> exception
                        // 认证失败处理（返回 401）
                        .authenticationEntryPoint(this::handleAuthenticationException)
                        // 权限不足处理（返回 403）
                        .accessDeniedHandler(this::handleAccessDeniedException)
                )

                // ==================== 6. 注册 JWT 过滤器 ====================
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS 跨域配置
     *
     * @return CorsConfigurationSource 实例
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 允许的请求来源（生产环境应配置具体域名）
        configuration.setAllowedOriginPatterns(List.of("*"));

        // 允许的 HTTP 方法
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        // 允许的请求头
        configuration.setAllowedHeaders(List.of("*"));

        // 允许携带 Cookie
        configuration.setAllowCredentials(true);

        // 预检请求缓存时间（秒）
        configuration.setMaxAge(3600L);

        // 暴露的响应头
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * 认证失败处理（返回 401 JSON 响应）
     *
     * @param request       HTTP 请求
     * @param response      HTTP 响应
     * @param authException 认证异常
     * @throws IOException IO 异常
     */
    private void handleAuthenticationException(HttpServletRequest request,
                                               HttpServletResponse response,
                                               AuthenticationException authException) throws IOException {
        log.warn("认证失败，请求路径: {}, 异常信息: {}", request.getRequestURI(), authException.getMessage());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        R<Void> result = R.unauthorized();
        result.setMsg("未登录或Token已过期，请重新登录");

        response.getWriter().write(objectMapper.writeValueAsString(result));
        response.getWriter().flush();
    }

    /**
     * 权限不足处理（返回 403 JSON 响应）
     *
     * @param request               HTTP 请求
     * @param response              HTTP 响应
     * @param accessDeniedException 权限不足异常
     * @throws IOException IO 异常
     */
    private void handleAccessDeniedException(HttpServletRequest request,
                                             HttpServletResponse response,
                                             AccessDeniedException accessDeniedException) throws IOException {
        log.warn("权限不足，请求路径: {}, 异常信息: {}", request.getRequestURI(), accessDeniedException.getMessage());

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        R<Void> result = R.forbidden();
        result.setMsg("权限不足，无法访问该资源");

        response.getWriter().write(objectMapper.writeValueAsString(result));
        response.getWriter().flush();
    }
}
