package com.unionbiz.admin.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * <p>用于记录接口操作日志，配合 LogAspect 切面使用</p>
 *
 * @author UnionBiz Team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /**
     * 操作模块
     */
    String module() default "";

    /**
     * 操作类型（如：新增、修改、删除、查询、导出）
     */
    String type() default "";

    /**
     * 操作描述
     */
    String description() default "";
}
