package com.unionbiz.service.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.common.utils.RedisUtils;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.regex.Pattern;

/**
 * 前台用户认证服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontAuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RedisUtils redisUtils;

    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final int SMS_CODE_EXPIRE = 300; // 5分钟

    /**
     * 发送验证码（Mock）
     * @return 生成的验证码（开发环境用）
     */
    public String sendVerifyCode(String phone) {
        // 检查发送频率限制
        String lastCode = redisUtils.get(SMS_CODE_PREFIX + phone);
        if (lastCode != null) {
            throw new BusinessException("验证码发送过于频繁，请稍后再试");
        }
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(1000000));
        // 存入Redis
        redisUtils.setEx(SMS_CODE_PREFIX + phone, code, SMS_CODE_EXPIRE);
        // TODO: 对接短信接口发送验证码
        log.info("发送验证码成功，phone: {}, code: {}", phone, code);
        return code;
    }

    /**
     * 手机号+验证码登录/注册
     */
    public User loginByPhone(String phone, String code) {
        // 校验验证码
        String cachedCode = redisUtils.get(SMS_CODE_PREFIX + phone);
        if (cachedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!cachedCode.equals(code)) {
            throw new BusinessException("验证码错误");
        }
        // 删除已使用的验证码
        redisUtils.delete(SMS_CODE_PREFIX + phone);

        // 查询用户是否存在
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            // 自动注册
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(phone.length() - 4));
            user.setStatus(1);
            userMapper.insert(user);
            log.info("新用户注册成功，userId: {}, phone: {}", user.getId(), phone);
        }

        // 校验状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用");
        }

        return user;
    }

    /**
     * 用户注册
     */
    public User register(String nickname, String phone, String password, String code) {
        // 参数校验
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (nickname.trim().length() < 2 || nickname.trim().length() > 20) {
            throw new BusinessException("用户名长度为2-20个字符");
        }
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("请输入正确的手机号");
        }
        if (password == null || password.length() < 6 || password.length() > 20) {
            throw new BusinessException("密码长度为6-20个字符");
        }

        // 校验验证码
        String cachedCode = redisUtils.get(SMS_CODE_PREFIX + phone);
        if (cachedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!cachedCode.equals(code)) {
            throw new BusinessException("验证码错误");
        }
        redisUtils.delete(SMS_CODE_PREFIX + phone);

        // 检查手机号是否已注册
        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (existing != null) {
            throw new BusinessException("该手机号已注册，请直接登录");
        }

        // 创建用户
        User user = new User();
        user.setNickname(nickname.trim());
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(password));
        user.setStatus(1);
        user.setUserType("h5");
        userMapper.insert(user);
        log.info("用户注册成功，userId: {}, phone: {}, nickname: {}", user.getId(), phone, nickname);

        return user;
    }

    /**
     * 微信登录（骨架 - 待对接真实微信API）
     */
    public User loginByWechat(String code) {
        // TODO: 通过code换取微信access_token → 获取用户信息
        // 1. 用code调用微信接口获取 openid 和 access_token
        // 2. 根据openid查询是否已有用户
        // 3. 如果没有，创建新用户（微信昵称/头像）
        // 4. 返回用户对象
        throw new BusinessException("微信登录功能暂未开放，敬请期待");
    }

    /**
     * 密码登录
     */
    public User loginByPassword(String phone, String password) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getPassword() == null) {
            throw new BusinessException("该账号未设置密码，请使用验证码登录");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用");
        }
        return user;
    }
}