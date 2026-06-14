package com.unionbiz.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 状态码枚举
 * <p>定义系统统一的状态码规范</p>
 *
 * @author UnionBiz Team
 */
@Getter
@AllArgsConstructor
public enum ResultCodeEnum {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 业务错误码（1xxx）
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已被禁用"),
    USER_PASSWORD_ERROR(1003, "密码错误"),
    USER_ALREADY_EXISTS(1004, "用户已存在"),
    PHONE_ALREADY_EXISTS(1005, "手机号已被注册"),
    VERIFICATION_CODE_ERROR(1006, "验证码错误或已过期"),
    VERIFICATION_CODE_EXPIRED(1007, "验证码已过期"),

    // 商品错误码（2xxx）
    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    PRODUCT_STOCK_NOT_ENOUGH(2003, "商品库存不足"),
    CATEGORY_NOT_FOUND(2004, "商品分类不存在"),
    CATEGORY_HAS_CHILDREN(2005, "该分类下存在子分类，无法删除"),
    CATEGORY_HAS_PRODUCTS(2006, "该分类下存在商品，无法删除"),

    // 订单错误码（3xxx）
    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态异常"),
    ORDER_ALREADY_PAID(3003, "订单已支付"),
    ORDER_ALREADY_CANCELLED(3004, "订单已取消"),
    ORDER_TIMEOUT_CANCELLED(3005, "订单超时已取消"),

    // 营销错误码（4xxx）
    COUPON_NOT_FOUND(4001, "优惠券不存在"),
    COUPON_NOT_AVAILABLE(4002, "优惠券不可用"),
    COUPON_ALREADY_RECEIVED(4003, "优惠券已领取"),
    COUPON_ALL_RECEIVED(4004, "优惠券已被领完"),
    COUPON_EXPIRED(4005, "优惠券已过期"),
    SECKILL_NOT_START(4006, "秒杀活动未开始"),
    SECKILL_ENDED(4007, "秒杀活动已结束"),
    SECKILL_STOCK_NOT_ENOUGH(4008, "秒杀商品库存不足"),
    SECKILL_ALREADY_BOUGHT(4009, "您已抢购过该商品"),
    BARGAIN_NOT_FOUND(4010, "砍价活动不存在"),
    BARGAIN_FINISHED(4011, "砍价已结束"),
    COMBINATION_NOT_FOUND(4012, "拼团活动不存在"),
    COMBINATION_FINISHED(4013, "拼团已结束"),

    // 系统错误码（9xxx）
    SYSTEM_ERROR(9001, "系统异常，请稍后重试"),
    DATA_NOT_EXIST(9002, "数据不存在"),
    DATA_ALREADY_EXIST(9003, "数据已存在"),
    OPERATION_FAILED(9004, "操作失败"),
    FILE_UPLOAD_FAILED(9005, "文件上传失败"),
    FILE_TYPE_ERROR(9006, "文件类型不支持"),
    FILE_SIZE_EXCEED(9007, "文件大小超出限制");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 提示信息
     */
    private final String msg;
}