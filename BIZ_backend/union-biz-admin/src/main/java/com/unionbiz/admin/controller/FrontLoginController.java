package com.unionbiz.admin.controller;

import com.unionbiz.admin.security.JwtUtil;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.service.FrontAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 前台用户认证控制器
 *
 * @author UnionBiz Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/front/auth")
@Tag(name = "前台用户认证", description = "用户登录、注册、验证码")
@RequiredArgsConstructor
public class FrontLoginController {

    private final FrontAuthService frontAuthService;
    private final JwtUtil jwtUtil;

    @Data
    public static class PhoneLoginRequest {
        private String phone;
        private String code;
    }

    @Data
    public static class PasswordLoginRequest {
        private String phone;
        private String password;
    }

    @Data
    public static class RegisterRequest {
        private String nickname;
        private String phone;
        private String password;
        private String code;
    }

    @Data
    public static class WechatLoginRequest {
        private String code;
    }

    @Data
    public static class SendCodeRequest {
        private String phone;
    }

    @PostMapping("/send-code")
    @Operation(summary = "发送验证码")
    public R<Map<String, String>> sendCode(@RequestBody SendCodeRequest request) {
        String code = frontAuthService.sendVerifyCode(request.getPhone());
        // 开发环境：将验证码返回给前端，方便测试
        Map<String, String> data = new HashMap<>(2);
        data.put("code", code);
        data.put("devMode", "true");
        return R.ok(data);
    }

    @PostMapping("/login/phone")
    @Operation(summary = "手机号+验证码登录")
    public R<Map<String, Object>> loginByPhone(@RequestBody PhoneLoginRequest request) {
        User user = frontAuthService.loginByPhone(request.getPhone(), request.getCode());
        return buildLoginResult(user);
    }

    @PostMapping("/login/password")
    @Operation(summary = "密码登录")
    public R<Map<String, Object>> loginByPassword(@RequestBody PasswordLoginRequest request) {
        User user = frontAuthService.loginByPassword(request.getPhone(), request.getPassword());
        return buildLoginResult(user);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户名+手机号+密码+验证码注册")
    public R<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        User user = frontAuthService.register(
                request.getNickname(), request.getPhone(),
                request.getPassword(), request.getCode());
        return buildLoginResult(user);
    }

    @PostMapping("/login/wechat")
    @Operation(summary = "微信登录", description = "微信OAuth2.0扫码登录（待对接）")
    public R<Map<String, Object>> loginByWechat(@RequestBody WechatLoginRequest request) {
        User user = frontAuthService.loginByWechat(request.getCode());
        return buildLoginResult(user);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户退出")
    public R<Void> logout() {
        return R.ok();
    }

    private R<Map<String, Object>> buildLoginResult(User user) {
        String token = jwtUtil.generateToken(user.getId(), 
                user.getPhone() != null ? user.getPhone() : "user_" + user.getId(), "user");
        
        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        data.put("expiresIn", 7200);
        
        Map<String, Object> userInfo = new HashMap<>(6);
        userInfo.put("id", user.getId());
        userInfo.put("phone", user.getPhone());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar());
        data.put("userInfo", userInfo);
        
        return R.ok(data);
    }
}