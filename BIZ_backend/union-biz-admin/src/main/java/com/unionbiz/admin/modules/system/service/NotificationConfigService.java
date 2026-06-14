package com.unionbiz.admin.modules.system.service;

import com.unionbiz.service.system.entity.NotificationConfig;

import java.util.List;

/**
 * 消息通知配置服务接口
 *
 * @author UnionBiz Team
 */
public interface NotificationConfigService {

    /**
     * 获取所有通知配置列表
     *
     * @return 通知配置列表
     */
    List<NotificationConfig> listAll();

    /**
     * 根据ID获取通知配置
     *
     * @param id 配置ID
     * @return 通知配置
     */
    NotificationConfig getById(Long id);

    /**
     * 根据通知类型获取通知配置
     *
     * @param notifyType 通知类型标识
     * @return 通知配置
     */
    NotificationConfig getByNotifyType(String notifyType);

    /**
     * 更新通知配置
     *
     * @param config 通知配置
     */
    void updateConfig(NotificationConfig config);

    /**
     * 更新通知渠道开关
     *
     * @param id              配置ID
     * @param wechatTemplate  公众号模板：0-禁用，1-启用（可选）
     * @param miniSubscribe   小程序订阅：0-禁用，1-启用（可选）
     * @param smsNotify       发送短信：0-禁用，1-启用（可选）
     */
    void updateChannelSwitch(Long id, Integer wechatTemplate, Integer miniSubscribe, Integer smsNotify);
}