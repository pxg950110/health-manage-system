package com.health.datacenter.alert.rule;

import com.health.datacenter.alert.entity.Alert;
import com.health.datacenter.alert.entity.AlertRule;

import java.util.Map;

/**
 * 预警规则接口
 */
public interface AlertRuleInterface {

    /**
     * 判断是否触发预警
     *
     * @param healthData 健康数据
     * @return 是否触发预警
     */
    boolean matches(Map<String, Object> healthData);

    /**
     * 获取预警类型
     */
    Alert.AlertType getAlertType();

    /**
     * 获取严重程度
     */
    Alert.AlertSeverity getSeverity();

    /**
     * 获取预警标题
     */
    String getTitle();

    /**
     * 获取预警描述
     */
    String getDescription(Map<String, Object> healthData);

    /**
     * 获取当前值
     */
    Object getCurrentValue(Map<String, Object> healthData);

    /**
     * 获取参考范围
     */
    String getReferenceRange();
}
