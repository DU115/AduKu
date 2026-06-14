package com.unionbiz.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一API响应结果封装
 * <p>所有接口统一返回此对象，前端根据 code 判断请求是否成功</p>
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "统一响应结果")
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "状态码：200成功，其他为失败", example = "200")
    private int code;

    @Schema(description = "提示信息", example = "操作成功")
    private String msg;

    @Schema(description = "返回数据")
    private T data;

    @Schema(description = "时间戳", example = "1700000000000")
    private long timestamp;

    public R() {
        this.timestamp = System.currentTimeMillis();
    }

    public R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功返回（无数据）
     */
    public static <T> R<T> ok() {
        return new R<>(200, "操作成功", null);
    }

    /**
     * 成功返回（带数据）
     */
    public static <T> R<T> ok(T data) {
        return new R<>(200, "操作成功", data);
    }

    /**
     * 成功返回（自定义消息 + 数据）
     */
    public static <T> R<T> ok(String msg, T data) {
        return new R<>(200, msg, data);
    }

    /**
     * 失败返回（默认消息）
     */
    public static <T> R<T> fail() {
        return new R<>(500, "操作失败", null);
    }

    /**
     * 失败返回（自定义消息）
     */
    public static <T> R<T> fail(String msg) {
        return new R<>(500, msg, null);
    }

    /**
     * 失败返回（自定义状态码 + 消息）
     */
    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }

    /**
     * 未认证（401）
     */
    public static <T> R<T> unauthorized() {
        return new R<>(401, "未登录或Token已过期", null);
    }

    /**
     * 无权限（403）
     */
    public static <T> R<T> forbidden() {
        return new R<>(403, "无权限访问", null);
    }

    /**
     * 资源不存在（404）
     */
    public static <T> R<T> notFound() {
        return new R<>(404, "资源不存在", null);
    }

    /**
     * 参数错误（400）
     */
    public static <T> R<T> badRequest(String msg) {
        return new R<>(400, msg, null);
    }
}