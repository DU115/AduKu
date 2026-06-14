package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.Coupon;
import com.unionbiz.service.marketing.entity.CouponRecord;
import com.unionbiz.service.marketing.service.FrontCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台优惠券接口控制器
 * <p>为H5用户端提供可领取优惠券列表、领取优惠券、我的优惠券接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/coupon")
@RequiredArgsConstructor
@Tag(name = "前台优惠券", description = "可领取优惠券列表、领取优惠券、我的优惠券")
public class FrontCouponController {

    private final FrontCouponService frontCouponService;

    @GetMapping("/list")
    @Operation(summary = "可领取优惠券列表", description = "获取当前可领取的优惠券列表（分页）")
    public R<Page<Coupon>> list(PageParam pageParam) {
        return R.ok(frontCouponService.getAvailableCouponList(pageParam));
    }

    @PostMapping("/receive/{couponId}")
    @Operation(summary = "领取优惠券", description = "用户领取指定优惠券")
    public R<CouponRecord> receive(@RequestAttribute("userId") Long userId,
                                    @PathVariable Long couponId) {
        CouponRecord record = frontCouponService.receiveCoupon(userId, couponId);
        return R.ok(record);
    }

    @GetMapping("/my")
    @Operation(summary = "我的优惠券", description = "获取用户的优惠券列表（可按状态筛选）")
    public R<Page<Map<String, Object>>> myCoupons(@RequestAttribute("userId") Long userId,
                                                    PageParam pageParam,
                                                    @RequestParam(required = false) Integer status) {
        return R.ok(frontCouponService.getMyCouponList(userId, pageParam, status));
    }

    @GetMapping("/detail/{recordId}")
    @Operation(summary = "优惠券记录详情", description = "获取优惠券领取记录详情（含优惠券信息）")
    public R<Map<String, Object>> detail(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long recordId) {
        return R.ok(frontCouponService.getCouponRecordDetail(userId, recordId));
    }
}