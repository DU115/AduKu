package com.unionbiz.service.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.service.system.entity.SysConfig;
import com.unionbiz.service.system.mapper.SysConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置参数管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class SysConfigService extends ServiceImpl<SysConfigMapper, SysConfig> {

    /**
     * 获取全部配置（Map形式）
     */
    public Map<String, String> getAllConfigMap() {
        List<SysConfig> configs = list();
        Map<String, String> map = new HashMap<>();
        for (SysConfig config : configs) {
            map.put(config.getConfigKey(), config.getConfigValue());
        }
        return map;
    }

    /**
     * 根据key获取配置值
     */
    public String getConfigValue(String key) {
        SysConfig config = getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 保存或更新配置
     */
    public void saveConfig(String key, String value, String description) {
        SysConfig existing = getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
        if (existing != null) {
            existing.setConfigValue(value);
            if (description != null) {
                existing.setDescription(description);
            }
            updateById(existing);
        } else {
            SysConfig config = new SysConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setDescription(description);
            save(config);
        }
        log.info("保存系统配置，key: {}, value: {}", key, value);
    }

    /**
     * 批量更新配置
     */
    public void batchUpdate(Map<String, String> configMap) {
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            saveConfig(entry.getKey(), entry.getValue(), null);
        }
        log.info("批量更新系统配置，count: {}", configMap.size());
    }
}