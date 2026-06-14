package com.unionbiz.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志记录注解
 * <p>标注在Controller方法上，自动记录操作日志</p>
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
     * 操作描述
     */
    String description() default "";
}