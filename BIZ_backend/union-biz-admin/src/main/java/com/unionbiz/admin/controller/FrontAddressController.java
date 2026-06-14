package com.unionbiz.admin.controller;

import com.unionbiz.common.dto.R;
import com.unionbiz.service.user.entity.UserAddress;
import com.unionbiz.service.user.service.FrontAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台收货地址接口控制器
 * <p>为H5用户端提供收货地址CRUD功能</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/address")
@RequiredArgsConstructor
@Tag(name = "前台收货地址", description = "用户端收货地址增删改查、设为默认")
public class FrontAddressController {

    private final FrontAddressService frontAddressService;

    @GetMapping("/list")
    @Operation(summary = "地址列表", description = "获取当前用户的收货地址列表")
    public R<List<UserAddress>> list(@RequestAttribute("userId") Long userId) {
        return R.ok(frontAddressService.getAddressList(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "地址详情", description = "根据ID获取收货地址详情")
    public R<UserAddress> detail(@RequestAttribute("userId") Long userId,
                                 @PathVariable Long id) {
        return R.ok(frontAddressService.getAddressDetail(userId, id));
    }

    @PostMapping("/add")
    @Operation(summary = "新增地址", description = "新增收货地址")
    public R<Void> add(@RequestAttribute("userId") Long userId,
                       @Valid @RequestBody UserAddress address) {
        frontAddressService.addAddress(userId, address);
        return R.ok();
    }

    @PutMapping("/update")
    @Operation(summary = "编辑地址", description = "编辑收货地址")
    public R<Void> update(@RequestAttribute("userId") Long userId,
                          @Valid @RequestBody UserAddress address) {
        frontAddressService.updateAddress(userId, address);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除地址", description = "删除收货地址")
    public R<Void> delete(@RequestAttribute("userId") Long userId,
                          @PathVariable Long id) {
        frontAddressService.deleteAddress(userId, id);
        return R.ok();
    }

    @PutMapping("/{id}/default")
    @Operation(summary = "设为默认", description = "将指定地址设为默认收货地址")
    public R<Void> setDefault(@RequestAttribute("userId") Long userId,
                              @PathVariable Long id) {
        frontAddressService.setDefaultAddress(userId, id);
        return R.ok();
    }
}