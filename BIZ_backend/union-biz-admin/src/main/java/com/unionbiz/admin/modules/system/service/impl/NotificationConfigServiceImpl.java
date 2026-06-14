package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.system.service.NotificationConfigService;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.NotificationConfig;
import com.unionbiz.service.system.mapper.NotificationConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 消息通知配置服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationConfigServiceImpl implements NotificationConfigService {

    private final NotificationConfigMapper notificationConfigMapper;

    @Override
    public List<NotificationConfig> listAll() {
        return notificationConfigMapper.selectList(
                new LambdaQueryWrapper<NotificationConfig>()
                        .orderByAsc(NotificationConfig::getId));
    }

    @Override
    public NotificationConfig getById(Long id) {
        NotificationConfig config = notificationConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException("通知配置不存在");
        }
        return config;
    }

    @Override
    public NotificationConfig getByNotifyType(String notifyType) {
        return notificationConfigMapper.selectOne(
                new LambdaQueryWrapper<NotificationConfig>()
                        .eq(NotificationConfig::getNotifyType, notifyType)
                        .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(NotificationConfig config) {
        NotificationConfig existing = notificationConfigMapper.selectById(config.getId());
        if (existing == null) {
            throw new BusinessException("通知配置不存在");
        }
        existing.setNotifyName(config.getNotifyName());
        existing.setSceneDesc(config.getSceneDesc());
        existing.setWechatTemplate(config.getWechatTemplate());
        existing.setMiniSubscribe(config.getMiniSubscribe());
        existing.setSmsNotify(config.getSmsNotify());
        notificationConfigMapper.updateById(existing);
        log.info("更新通知配置成功，id: {}，notifyType: {}", existing.getId(), existing.getNotifyType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChannelSwitch(Long id, Integer wechatTemplate, Integer miniSubscribe, Integer smsNotify) {
        NotificationConfig existing = notificationConfigMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("通知配置不存在");
        }
        if (wechatTemplate != null) {
            existing.setWechatTemplate(wechatTemplate);
        }
        if (miniSubscribe != null) {
            existing.setMiniSubscribe(miniSubscribe);
        }
        if (smsNotify != null) {
            existing.setSmsNotify(smsNotify);
        }
        notificationConfigMapper.updateById(existing);
        log.info("更新通知渠道开关成功，id: {}，wechat: {}，mini: {}，sms: {}",
                id, existing.getWechatTemplate(), existing.getMiniSubscribe(), existing.getSmsNotify());
    }
}