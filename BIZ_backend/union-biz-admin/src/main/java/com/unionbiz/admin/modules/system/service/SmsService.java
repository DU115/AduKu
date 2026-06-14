package com.unionbiz.admin.modules.system.service;

/**
 * 短信发送服务接口（Mock实现）
 * <p>对接短信接口的Mock实现，开发/测试阶段模拟短信发送，记录发送日志</p>
 *
 * @author UnionBiz Team
 */
public interface SmsService {

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否发送成功
     */
    boolean sendVerifyCode(String phone, String code);

    /**
     * 发送订单通知短信
     *
     * @param phone      手机号
     * @param notifyType 通知类型（order_create/order_deliver/order_receive/order_refund）
     * @param params     模板参数（如订单号、金额等）
     * @return 是否发送成功
     */
    boolean sendOrderNotify(String phone, String notifyType, String... params);

    /**
     * 发送营销通知短信
     *
     * @param phone      手机号
     * @param notifyType 通知类型（coupon_expire/seckill_start等）
     * @param params     模板参数
     * @return 是否发送成功
     */
    boolean sendMarketingNotify(String phone, String notifyType, String... params);

    /**
     * 通用短信发送
     *
     * @param phone   手机号
     * @param content 短信内容
     * @return 是否发送成功
     */
    boolean sendSms(String phone, String content);
}