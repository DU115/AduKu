package com.unionbiz.admin.modules.system.service;

/**
 * 统一消息通知调度服务接口
 * <p>根据NotificationConfig配置，自动选择可用的通知渠道（短信/公众号/小程序）发送通知</p>
 *
 * @author UnionBiz Team
 */
public interface NotificationService {

    /**
     * 发送订单相关通知
     *
     * @param notifyType 通知类型（order_create/order_deliver/order_receive/order_refund）
     * @param userId     用户ID
     * @param phone      用户手机号
     * @param params     模板参数（订单号、金额等）
     */
    void sendOrderNotification(String notifyType, Long userId, String phone, String... params);

    /**
     * 发送营销活动通知
     *
     * @param notifyType 通知类型（coupon_expire/seckill_start/bargain_success/combination_success）
     * @param userId     用户ID
     * @param phone      用户手机号
     * @param params     模板参数
     */
    void sendMarketingNotification(String notifyType, Long userId, String phone, String... params);

    /**
     * 发送通用通知
     *
     * @param notifyType 通知类型
     * @param userId     用户ID
     * @param phone      用户手机号
     * @param content    通知内容
     */
    void sendGeneralNotification(String notifyType, Long userId, String phone, String content);

    /**
     * 发送验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否发送成功
     */
    boolean sendVerifyCode(String phone, String code);
}