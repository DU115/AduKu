package com.unionbiz.admin.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义权限校验注解
 * <p>用于 Controller 方法或类上，声明访问该接口所需的权限标识</p>
 * <p>配合 PermissionAspect 切面使用，实现接口级别的权限校验</p>
 *
 * <p>权限标识格式建议：模块:功能:操作，例如：</p>
 * <ul>
 *     <li>product:list:view — 商品列表查看</li>
 *     <li>product:info:edit — 商品信息编辑</li>
 *     <li>order:info:export — 订单信息导出</li>
 *     <li>system:user:add — 系统用户添加</li>
 * </ul>
 *
 * <p>使用示例：</p>
 * <pre>
 * {@literal @}RequiresPermission("product:list:view")
 * {@literal @}GetMapping("/list")
 * public R<PageResult<ProductVO>> list(ProductQuery query) {
 *     // 业务逻辑
 * }
 * </pre>
 *
 * @author UnionBiz Team
 * @see PermissionAspect
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 权限标识
     * <p>格式：模块:功能:操作</p>
     *
     * @return 权限标识字符串
     */
    String value() default "";

    /**
     * 权限描述（用于日志记录和文档生成）
     *
     * @return 权限描述
     */
    String description() default "";
}
