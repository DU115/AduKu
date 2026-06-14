package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息通知配置实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification_config")
@Schema(description = "消息通知配置")
public class NotificationConfig extends BaseEntity {

    @Schema(description = "通知类型标识")
    private String notifyType;

    @Schema(description = "通知名称")
    private String notifyName;

    @Schema(description = "场景说明")
    private String sceneDesc;

    @Schema(description = "公众号模板：0-禁用，1-启用")
    private Integer wechatTemplate;

    @Schema(description = "小程序订阅：0-禁用，1-启用")
    private Integer miniSubscribe;

    @Schema(description = "发送短信：0-禁用，1-启用")
    private Integer smsNotify;
}