package com.unionbiz.admin.controller;

import com.unionbiz.admin.controller.dto.CartAddDTO;
import com.unionbiz.admin.controller.dto.CartCheckDTO;
import com.unionbiz.admin.controller.dto.CartUpdateNumDTO;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.cart.entity.Cart;
import com.unionbiz.service.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 前台购物车接口控制器
 * <p>为H5用户端提供购物车增删改查、勾选等接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/cart")
@RequiredArgsConstructor
@Tag(name = "前台购物车", description = "用户端购物车列表、添加、修改数量、删除、勾选")
public class FrontCartController {

    private final CartService cartService;

    @GetMapping("/list")
    @Operation(summary = "购物车列表", description = "获取当前用户的购物车商品列表")
    public R<List<Cart>> list(@RequestAttribute("userId") Long userId) {
        return R.ok(cartService.getCartList(userId));
    }

    @PostMapping("/add")
    @Operation(summary = "添加购物车", description = "将商品添加到购物车，同商品同SKU合并数量")
    public R<Void> add(@RequestAttribute("userId") Long userId,
                       @Valid @RequestBody CartAddDTO request) {
        cartService.addToCart(userId, request.getProductId(), request.getSkuId(), request.getNum());
        return R.ok();
    }

    @PutMapping("/num")
    @Operation(summary = "修改数量", description = "修改购物车商品数量")
    public R<Void> updateNum(@RequestAttribute("userId") Long userId,
                             @Valid @RequestBody CartUpdateNumDTO request) {
        cartService.updateNum(userId, request.getCartId(), request.getNum());
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除购物车项", description = "删除指定购物车项")
    public R<Void> delete(@RequestAttribute("userId") Long userId,
                          @PathVariable Long id) {
        cartService.deleteCart(userId, id);
        return R.ok();
    }

    @PutMapping("/check")
    @Operation(summary = "勾选/取消勾选", description = "批量勾选或取消勾选购物车项，cartIds为空则全选/取消全选")
    public R<Void> check(@RequestAttribute("userId") Long userId,
                         @Valid @RequestBody CartCheckDTO request) {
        cartService.checkCart(userId, request.getCartIds(), request.getChecked());
        return R.ok();
    }

    @GetMapping("/count")
    @Operation(summary = "购物车总数", description = "获取购物车商品总数（用于TabBar角标）")
    public R<Map<String, Integer>> count(@RequestAttribute("userId") Long userId) {
        int count = cartService.getCartCount(userId);
        return R.ok(Map.of("count", count));
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车", description = "清空当前用户全部购物车商品")
    public R<Void> clear(@RequestAttribute("userId") Long userId) {
        cartService.clearAllCarts(userId);
        return R.ok();
    }
}
