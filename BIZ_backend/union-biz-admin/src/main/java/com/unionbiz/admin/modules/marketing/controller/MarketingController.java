package com.unionbiz.admin.modules.marketing.controller;

import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.BargainActivity;
import com.unionbiz.service.marketing.entity.CombinationActivity;
import com.unionbiz.service.marketing.entity.SeckillActivity;
import com.unionbiz.service.marketing.entity.SeckillProduct;
import com.unionbiz.service.marketing.service.BargainService;
import com.unionbiz.service.marketing.service.CombinationService;
import com.unionbiz.service.marketing.service.SeckillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 营销活动管理控制器（秒杀/砍价/拼团）
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/marketing")
@RequiredArgsConstructor
@Tag(name = "营销活动管理", description = "秒杀/砍价/拼团活动CRUD接口")
public class MarketingController {

    private final SeckillService seckillService;
    private final BargainService bargainService;
    private final CombinationService combinationService;

    // ==================== 秒杀活动 ====================

    @GetMapping("/seckill/list")
    @RequiresPermission(value = "marketing:seckill:list", description = "秒杀活动列表查询")
    @Operation(summary = "秒杀活动列表", description = "分页查询秒杀活动列表")
    public R<?> seckillList(PageParam pageParam,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) Integer status) {
        return R.ok(seckillService.getPage(pageParam, name, status));
    }

    @GetMapping("/seckill/{id}")
    @RequiresPermission(value = "marketing:seckill:query", description = "秒杀活动详情查询")
    @Operation(summary = "秒杀活动详情", description = "根据ID查询秒杀活动详情（含秒杀商品）")
    public R<Map<String, Object>> seckillGetById(@PathVariable Long id) {
        return R.ok(seckillService.getActivityDetail(id));
    }

    @PostMapping("/seckill")
    @RequiresPermission(value = "marketing:seckill:add", description = "新增秒杀活动")
    @Operation(summary = "新增秒杀活动", description = "创建新秒杀活动")
    public R<Long> seckillCreate(@Valid @RequestBody SeckillActivity activity) {
        seckillService.addActivity(activity);
        return R.ok(activity.getId());
    }

    @PutMapping("/seckill/{id}")
    @RequiresPermission(value = "marketing:seckill:edit", description = "修改秒杀活动")
    @Operation(summary = "修改秒杀活动", description = "更新秒杀活动信息")
    public R<Void> seckillUpdate(@PathVariable Long id, @Valid @RequestBody SeckillActivity activity) {
        activity.setId(id);
        seckillService.updateActivity(activity);
        return R.ok();
    }

    @DeleteMapping("/seckill/{id}")
    @RequiresPermission(value = "marketing:seckill:remove", description = "删除秒杀活动")
    @Operation(summary = "删除秒杀活动", description = "删除秒杀活动")
    public R<Void> seckillDelete(@PathVariable Long id) {
        seckillService.deleteActivity(id);
        return R.ok();
    }

    // ==================== 秒杀商品 ====================

    @GetMapping("/seckill/{activityId}/products")
    @RequiresPermission(value = "marketing:seckill:list", description = "秒杀商品列表查询")
    @Operation(summary = "秒杀商品列表", description = "查询活动下的秒杀商品列表")
    public R<List<Map<String, Object>>> seckillProductList(@PathVariable Long activityId) {
        return R.ok(seckillService.getSeckillProducts(activityId));
    }

    @PostMapping("/seckill/product")
    @RequiresPermission(value = "marketing:seckill:add", description = "新增秒杀商品")
    @Operation(summary = "新增秒杀商品", description = "新增秒杀商品")
    public R<Void> seckillProductAdd(@Valid @RequestBody SeckillProduct seckillProduct) {
        seckillService.addSeckillProduct(seckillProduct);
        return R.ok();
    }

    @PutMapping("/seckill/product/{id}")
    @RequiresPermission(value = "marketing:seckill:edit", description = "修改秒杀商品")
    @Operation(summary = "修改秒杀商品", description = "修改秒杀商品信息")
    public R<Void> seckillProductUpdate(@PathVariable Long id, @Valid @RequestBody SeckillProduct seckillProduct) {
        seckillProduct.setId(id);
        seckillService.updateSeckillProduct(seckillProduct);
        return R.ok();
    }

    @DeleteMapping("/seckill/product/{id}")
    @RequiresPermission(value = "marketing:seckill:remove", description = "删除秒杀商品")
    @Operation(summary = "删除秒杀商品", description = "删除秒杀商品")
    public R<Void> seckillProductDelete(@PathVariable Long id) {
        seckillService.deleteSeckillProduct(id);
        return R.ok();
    }

    // ==================== 砍价活动 ====================

    @GetMapping("/bargain/list")
    @RequiresPermission(value = "marketing:bargain:list", description = "砍价活动列表查询")
    @Operation(summary = "砍价活动列表", description = "分页查询砍价活动列表")
    public R<?> bargainList(PageParam pageParam,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) Integer status) {
        return R.ok(bargainService.getPage(pageParam, name, status));
    }

    @GetMapping("/bargain/{id}")
    @RequiresPermission(value = "marketing:bargain:query", description = "砍价活动详情查询")
    @Operation(summary = "砍价活动详情", description = "根据ID查询砍价活动详情")
    public R<BargainActivity> bargainGetById(@PathVariable Long id) {
        BargainActivity activity = bargainService.getById(id);
        if (activity == null) {
            return R.fail("砍价活动不存在");
        }
        return R.ok(activity);
    }

    @PostMapping("/bargain")
    @RequiresPermission(value = "marketing:bargain:add", description = "新增砍价活动")
    @Operation(summary = "新增砍价活动", description = "创建新砍价活动")
    public R<Long> bargainCreate(@Valid @RequestBody BargainActivity activity) {
        bargainService.addActivity(activity);
        return R.ok(activity.getId());
    }

    @PutMapping("/bargain/{id}")
    @RequiresPermission(value = "marketing:bargain:edit", description = "修改砍价活动")
    @Operation(summary = "修改砍价活动", description = "更新砍价活动信息")
    public R<Void> bargainUpdate(@PathVariable Long id, @Valid @RequestBody BargainActivity activity) {
        activity.setId(id);
        bargainService.updateActivity(activity);
        return R.ok();
    }

    @DeleteMapping("/bargain/{id}")
    @RequiresPermission(value = "marketing:bargain:remove", description = "删除砍价活动")
    @Operation(summary = "删除砍价活动", description = "删除砍价活动")
    public R<Void> bargainDelete(@PathVariable Long id) {
        bargainService.deleteActivity(id);
        return R.ok();
    }

    // ==================== 拼团活动 ====================

    @GetMapping("/combination/list")
    @RequiresPermission(value = "marketing:combination:list", description = "拼团活动列表查询")
    @Operation(summary = "拼团活动列表", description = "分页查询拼团活动列表")
    public R<?> combinationList(PageParam pageParam,
                                @RequestParam(required = false) String name,
                                @RequestParam(required = false) Integer status) {
        return R.ok(combinationService.getPage(pageParam, name, status));
    }

    @GetMapping("/combination/{id}")
    @RequiresPermission(value = "marketing:combination:query", description = "拼团活动详情查询")
    @Operation(summary = "拼团活动详情", description = "根据ID查询拼团活动详情")
    public R<CombinationActivity> combinationGetById(@PathVariable Long id) {
        CombinationActivity activity = combinationService.getById(id);
        if (activity == null) {
            return R.fail("拼团活动不存在");
        }
        return R.ok(activity);
    }

    @PostMapping("/combination")
    @RequiresPermission(value = "marketing:combination:add", description = "新增拼团活动")
    @Operation(summary = "新增拼团活动", description = "创建新拼团活动")
    public R<Long> combinationCreate(@Valid @RequestBody CombinationActivity activity) {
        combinationService.addActivity(activity);
        return R.ok(activity.getId());
    }

    @PutMapping("/combination/{id}")
    @RequiresPermission(value = "marketing:combination:edit", description = "修改拼团活动")
    @Operation(summary = "修改拼团活动", description = "更新拼团活动信息")
    public R<Void> combinationUpdate(@PathVariable Long id, @Valid @RequestBody CombinationActivity activity) {
        activity.setId(id);
        combinationService.updateActivity(activity);
        return R.ok();
    }

    @DeleteMapping("/combination/{id}")
    @RequiresPermission(value = "marketing:combination:remove", description = "删除拼团活动")
    @Operation(summary = "删除拼团活动", description = "删除拼团活动")
    public R<Void> combinationDelete(@PathVariable Long id) {
        combinationService.deleteActivity(id);
        return R.ok();
    }
}