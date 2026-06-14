package com.unionbiz.admin.modules.system.service.impl;

import com.unionbiz.admin.modules.system.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 短信发送服务Mock实现类
 * <p>开发/测试阶段模拟短信发送，记录发送日志，不实际调用短信网关</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Override
    public boolean sendVerifyCode(String phone, String code) {
        log.info("[Mock短信] 发送验证码，手机号: {}，验证码: {}", phone, code);
        // 模拟发送成功
        return true;
    }

    @Override
    public boolean sendOrderNotify(String phone, String notifyType, String... params) {
        StringBuilder paramStr = new StringBuilder();
        for (String param : params) {
            if (paramStr.length() > 0) {
                paramStr.append(", ");
            }
            paramStr.append(param);
        }
        log.info("[Mock短信] 发送订单通知，手机号: {}，通知类型: {}，参数: {}", phone, notifyType, paramStr);
        return true;
    }

    @Override
    public boolean sendMarketingNotify(String phone, String notifyType, String... params) {
        StringBuilder paramStr = new StringBuilder();
        for (String param : params) {
            if (paramStr.length() > 0) {
                paramStr.append(", ");
            }
            paramStr.append(param);
        }
        log.info("[Mock短信] 发送营销通知，手机号: {}，通知类型: {}，参数: {}", phone, notifyType, paramStr);
        return true;
    }

    @Override
    public boolean sendSms(String phone, String content) {
        log.info("[Mock短信] 发送通用短信，手机号: {}，内容: {}", phone, content);
        return true;
    }
}