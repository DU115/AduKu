package com.unionbiz.admin.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * <p>负责 JWT Token 的生成、解析、校验等功能</p>
 * <p>使用 HMAC-SHA256 算法进行签名，支持配置 Token 有效期</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
public class JwtUtil {

    /**
     * JWT 签名密钥（从配置文件读取，生产环境应使用更安全的密钥）
     */
    @Value("${jwt.secret:UnionBizSecretKey2024MustBeLongEnoughForHS256Algorithm}")
    private String secret;

    /**
     * Token 有效期（毫秒），默认2小时
     */
    @Value("${jwt.expiration:7200000}")
    private long expiration;

    /**
     * Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Authorization 请求头名称
     */
    public static final String HEADER_NAME = "Authorization";

    /**
     * 生成签名密钥
     *
     * @return SecretKey 对象
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param roleCode 角色标识（如 admin、user）
     * @return 生成的 JWT Token 字符串（不含 Bearer 前缀）
     */
    public String generateToken(Long userId, String username, String roleCode) {
        Map<String, Object> claims = new HashMap<>(3);
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roleCode", roleCode);

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        String token = Jwts.builder()
                .claims(claims)                    // 设置自定义声明
                .subject(String.valueOf(userId))   // 设置主题（用户ID）
                .issuedAt(now)                     // 设置签发时间
                .expiration(expiryDate)            // 设置过期时间
                .signWith(getSigningKey())         // 使用 HMAC-SHA256 签名
                .compact();

        log.debug("生成JWT Token成功，用户ID: {}, 用户名: {}, 过期时间: {}", userId, username, expiryDate);
        return token;
    }

    /**
     * 解析 JWT Token，获取 Claims
     *
     * @param token JWT Token 字符串（不含 Bearer 前缀）
     * @return Claims 对象，包含 Token 中的所有声明
     * @throws ExpiredJwtException    Token 已过期
     * @throws MalformedJwtException  Token 格式错误
     * @throws SecurityException      Token 签名验证失败
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 Token 中获取用户ID
     *
     * @param token JWT Token 字符串
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从 Token 中获取用户名
     *
     * @param token JWT Token 字符串
     * @return 用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    /**
     * 从 Token 中获取角色标识
     *
     * @param token JWT Token 字符串
     * @return 角色标识
     */
    public String getRoleCode(String token) {
        Claims claims = parseToken(token);
        return claims.get("roleCode", String.class);
    }

    /**
     * 验证 Token 是否有效（格式正确且未过期）
     *
     * @param token JWT Token 字符串
     * @return true=有效，false=无效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            // 检查是否过期
            return !claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token 已过期: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT Token 格式错误: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT Token 签名验证失败: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的 JWT Token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT Token 参数异常: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 从 Authorization 请求头中提取 Token
     *
     * @param authorizationHeader Authorization 请求头的值
     * @return 提取的 Token 字符串（不含 Bearer 前缀），如果格式不正确返回 null
     */
    public String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith(TOKEN_PREFIX)) {
            return authorizationHeader.substring(TOKEN_PREFIX.length()).trim();
        }
        return null;
    }
}
