package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.distribution.entity.DistributionUser;
import com.unionbiz.service.distribution.mapper.DistributionUserMapper;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import com.unionbiz.service.finance.mapper.UserBalanceLogMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.service.FrontUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.unionbiz.admin.service.FileUploadService;

/**
 * 前台用户中心接口控制器
 * <p>为H5用户端提供用户信息、余额记录、佣金记录等接口</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/front/user")
@RequiredArgsConstructor
@Tag(name = "前台用户中心", description = "用户端个人信息、余额记录、佣金记录")
public class Front {

    private final FrontUserService frontUserService;
    private final UserBalanceLogMapper userBalanceLogMapper;
    private final DistributionUserMapper distributionUserMapper;
    private final FileUploadService fileUploadService;

    @Data
    public static class UpdateUserRequest {
        private String nickname;
        private String avatar;
    }

    @GetMapping("/info")
    @Operation(summary = "用户信息", description = "获取当前登录用户的详细信息（含余额、积分、等级）")
    public R<User> info(@RequestAttribute("userId") Long userId) {
        return R.ok(frontUserService.getUserInfo(userId));
    }

    @PutMapping("/info")
    @Operation(summary = "更新用户信息", description = "更新昵称和头像")
    public R<Void> updateInfo(@RequestAttribute("userId") Long userId,
                              @RequestBody UpdateUserRequest request) {
        frontUserService.updateUserInfo(userId, request.getNickname(), request.getAvatar());
        return R.ok();
    }

    @PostMapping("/avatar")
    @Operation(summary = "上传头像", description = "上传用户头像图片，返回图片URL")
    public R<String> uploadAvatar(@RequestAttribute("userId") Long userId,
                                  @RequestParam("file") MultipartFile file) {
        log.info("头像上传请求，userId: {}, fileName: {}, size: {}, contentType: {}",
                userId,
                file != null ? file.getOriginalFilename() : "null",
                file != null ? file.getSize() : 0,
                file != null ? file.getContentType() : "null");
        String url = fileUploadService.uploadImage(file, null, null, null, null);
        return R.ok(url);
    }

    @GetMapping("/balance/log")
    @Operation(summary = "余额记录", description = "查询当前用户的余额变动记录")
    public R<Page<UserBalanceLog>> balanceLog(@RequestAttribute("userId") Long userId,
                                               PageParam pageParam,
                                               @RequestParam(required = false) String type) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBalanceLog::getUserId, userId);
        if (type != null && !type.isBlank()) {
            wrapper.eq(UserBalanceLog::getType, type);
        }
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = userBalanceLogMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
        return R.ok(page);
    }

    @GetMapping("/commission/log")
    @Operation(summary = "佣金记录", description = "查询当前用户的佣金变动记录")
    public R<Page<UserBalanceLog>> commissionLog(@RequestAttribute("userId") Long userId,
                                                  PageParam pageParam) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBalanceLog::getUserId, userId);
        wrapper.eq(UserBalanceLog::getType, "commission");
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = userBalanceLogMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
        return R.ok(page);
    }

    @GetMapping("/commission/info")
    @Operation(summary = "佣金概览", description = "获取当前用户的分销佣金概览信息")
    public R<DistributionUser> commissionInfo(@RequestAttribute("userId") Long userId) {
        DistributionUser info = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
        return R.ok(info);
    }
}