package com.unionbiz.common.exception;

import com.unionbiz.common.enums.ResultCodeEnum;
import lombok.Getter;

import java.io.Serial;

/**
 * 自定义业务异常
 * <p>业务逻辑异常统一抛出此异常，由全局异常处理器统一捕获处理</p>
 *
 * @author UnionBiz Team
 */
@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 错误状态码
     */
    private final int code;

    /**
     * 使用枚举构造异常
     */
    public BusinessException(ResultCodeEnum resultCodeEnum) {
        super(resultCodeEnum.getMsg());
        this.code = resultCodeEnum.getCode();
    }

    /**
     * 使用枚举 + 自定义消息构造异常
     */
    public BusinessException(ResultCodeEnum resultCodeEnum, String message) {
        super(message);
        this.code = resultCodeEnum.getCode();
    }

    /**
     * 使用状态码 + 消息构造异常
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 使用消息构造异常（默认500状态码）
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }
}