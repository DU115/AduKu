package com.unionbiz.admin.modules.system.service.impl;

import com.unionbiz.admin.modules.system.service.NotificationConfigService;
import com.unionbiz.admin.modules.system.service.NotificationService;
import com.unionbiz.admin.modules.system.service.SmsService;
import com.unionbiz.service.system.entity.NotificationConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 统一消息通知调度服务实现类
 * <p>根据NotificationConfig配置，自动选择可用的通知渠道（短信/公众号/小程序）发送通知</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SmsService smsService;
    private final NotificationConfigService notificationConfigService;

    @Override
    public void sendOrderNotification(String notifyType, Long userId, String phone, String... params) {
        NotificationConfig config = notificationConfigService.getByNotifyType(notifyType);
        if (config == null) {
            log.warn("未找到通知配置，notifyType: {}", notifyType);
            return;
        }
        // 根据渠道开关决定发送方式
        if (config.getSmsNotify() != null && config.getSmsNotify() == 1) {
            String content = buildOrderContent(notifyType, params);
            smsService.sendSms(phone, content);
            log.info("订单通知已通过短信发送，userId: {}，notifyType: {}", userId, notifyType);
        }
        if (config.getWechatTemplate() != null && config.getWechatTemplate() == 1) {
            log.info("订单通知-公众号模板消息（待实现），userId: {}，notifyType: {}", userId, notifyType);
        }
        if (config.getMiniSubscribe() != null && config.getMiniSubscribe() == 1) {
            log.info("订单通知-小程序订阅消息（待实现），userId: {}，notifyType: {}", userId, notifyType);
        }
    }

    @Override
    public void sendMarketingNotification(String notifyType, Long userId, String phone, String... params) {
        NotificationConfig config = notificationConfigService.getByNotifyType(notifyType);
        if (config == null) {
            log.warn("未找到通知配置，notifyType: {}", notifyType);
            return;
        }
        if (config.getSmsNotify() != null && config.getSmsNotify() == 1) {
            String content = buildMarketingContent(notifyType, params);
            smsService.sendSms(phone, content);
            log.info("营销通知已通过短信发送，userId: {}，notifyType: {}", userId, notifyType);
        }
        if (config.getWechatTemplate() != null && config.getWechatTemplate() == 1) {
            log.info("营销通知-公众号模板消息（待实现），userId: {}，notifyType: {}", userId, notifyType);
        }
        if (config.getMiniSubscribe() != null && config.getMiniSubscribe() == 1) {
            log.info("营销通知-小程序订阅消息（待实现），userId: {}，notifyType: {}", userId, notifyType);
        }
    }

    @Override
    public void sendGeneralNotification(String notifyType, Long userId, String phone, String content) {
        log.info("发送通用通知，userId: {}，notifyType: {}，phone: {}", userId, notifyType, phone);
        smsService.sendSms(phone, content);
    }

    @Override
    public boolean sendVerifyCode(String phone, String code) {
        return smsService.sendVerifyCode(phone, code);
    }

    /**
     * 构建订单通知内容
     */
    private String buildOrderContent(String notifyType, String... params) {
        return switch (notifyType) {
            case "order_create" -> String.format("【聚商盈】您的订单%s已创建，金额%s元，请及时支付。", params.length > 0 ? params[0] : "", params.length > 1 ? params[1] : "");
            case "order_deliver" -> String.format("【聚商盈】您的订单%s已发货，物流单号%s，请注意查收。", params.length > 0 ? params[0] : "", params.length > 1 ? params[1] : "");
            case "order_receive" -> String.format("【聚商盈】您的订单%s已确认收货，感谢您的购买。", params.length > 0 ? params[0] : "");
            case "order_refund" -> String.format("【聚商盈】您的订单%s退款申请已审核，退款金额%s元。", params.length > 0 ? params[0] : "", params.length > 1 ? params[1] : "");
            default -> String.format("【聚商盈】订单通知：%s", notifyType);
        };
    }

    /**
     * 构建营销通知内容
     */
    private String buildMarketingContent(String notifyType, String... params) {
        return switch (notifyType) {
            case "coupon_expire" -> String.format("【聚商盈】您有一张优惠券即将过期，请尽快使用。");
            case "seckill_start" -> String.format("【聚商盈】秒杀活动即将开始，快来抢购吧！");
            case "bargain_success" -> String.format("【聚商盈】恭喜您砍价成功，快去下单吧！");
            case "combination_success" -> String.format("【聚商盈】拼团成功，快去支付吧！");
            default -> String.format("【聚商盈】活动通知：%s", notifyType);
        };
    }
}