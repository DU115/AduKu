package com.unionbiz.admin.modules.marketing.controller;

import com.unionbiz.admin.modules.marketing.service.CouponService;
import com.unionbiz.admin.modules.marketing.vo.CouponVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.Coupon;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 优惠券管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/coupon")
@RequiredArgsConstructor
@Tag(name = "优惠券管理", description = "优惠券CRUD接口")
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/list")
    @RequiresPermission(value = "marketing:coupon:list", description = "优惠券列表查询")
    @Operation(summary = "优惠券列表", description = "分页查询优惠券列表")
    public R<List<CouponVO>> list(PageParam pageParam,
                                  @RequestParam(required = false) String name,
                                  @RequestParam(required = false) Integer type,
                                  @RequestParam(required = false) Integer status) {
        return couponService.listCoupons(pageParam, name, type, status);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "marketing:coupon:query", description = "优惠券详情查询")
    @Operation(summary = "优惠券详情", description = "根据ID查询优惠券详情")
    public R<CouponVO> getById(@PathVariable Long id) {
        return R.ok(couponService.getCouponById(id));
    }

    @PostMapping
    @RequiresPermission(value = "marketing:coupon:add", description = "新增优惠券")
    @Operation(summary = "新增优惠券", description = "创建新优惠券")
    public R<Long> create(@Valid @RequestBody Coupon coupon) {
        return R.ok(couponService.createCoupon(coupon));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "marketing:coupon:edit", description = "修改优惠券")
    @Operation(summary = "修改优惠券", description = "更新优惠券信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody Coupon coupon) {
        couponService.updateCoupon(id, coupon);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "marketing:coupon:remove", description = "删除优惠券")
    @Operation(summary = "删除优惠券", description = "删除优惠券")
    public R<Void> delete(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return R.ok();
    }
}
