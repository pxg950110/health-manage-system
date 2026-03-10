package com.health.datacenter.alert.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 检验预警规则引擎
 * 支持动态规则配置和匹配
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LabAlertRuleEngine {

    private final ObjectMapper objectMapper;

    /**
     * 规则缓存: itemCode -> List<LabAlertRule>
     */
    private final Map<String, List<LabAlertRule>> ruleCache = new ConcurrentHashMap<>();

    /**
     * 初始化规则引擎
     */
    @PostConstruct
    public void init() {
        loadRules();
        log.info("检验预警规则引擎初始化完成，加载规则数: {}", ruleCache.size());
    }

    /**
     * 加载规则配置
     */
    private void loadRules() {
        try {
            ClassPathResource resource = new ClassPathResource("lab-alert-rules.yml");
            if (resource.exists()) {
                // TODO: 解析YAML格式的规则配置
                log.info("从lab-alert-rules.yml加载规则");
            } else {
                // 加载默认规则
                loadDefaultRules();
            }
        } catch (Exception e) {
            log.error("加载规则配置失败，使用默认规则", e);
            loadDefaultRules();
        }
    }

    /**
     * 加载默认规则
     */
    private void loadDefaultRules() {
        // 糖尿病相关规则
        addRule(createRule("GLU", "空腹血糖", "DIABETES",
                "yellow", 7.0, 11.1, null, null,
                "空腹血糖偏高，建议注意饮食控制"));
        addRule(createRule("GLU", "空腹血糖", "DIABETES",
                "orange", 11.1, 16.0, null, null,
                "血糖控制不佳，建议尽快就医调整用药"));
        addRule(createRule("GLU", "空腹血糖", "DIABETES",
                "red", 16.0, null, null, null,
                "血糖严重偏高，存在酮症酸中毒风险，请立即就医"));

        addRule(createRule("HBA1C", "糖化血红蛋白", "DIABETES",
                "orange", 8.0, null, null, null,
                "糖化血红蛋白超标，血糖控制不理想"));

        // 高血压相关规则
        addRule(createRule("SBP", "收缩压", "HYPERTENSION",
                "yellow", 140.0, 160.0, null, null,
                "血压偏高，建议注意休息"));
        addRule(createRule("SBP", "收缩压", "HYPERTENSION",
                "orange", 160.0, 180.0, null, null,
                "血压明显偏高，建议就医调整用药"));
        addRule(createRule("SBP", "收缩压", "HYPERTENSION",
                "red", 180.0, null, null, null,
                "血压严重偏高，存在心脑血管意外风险，请立即就医"));

        addRule(createRule("DBP", "舒张压", "HYPERTENSION",
                "yellow", 90.0, 100.0, null, null,
                "舒张压偏高，建议注意休息"));
        addRule(createRule("DBP", "舒张压", "HYPERTENSION",
                "orange", 100.0, 110.0, null, null,
                "舒张压明显偏高，建议就医"));
        addRule(createRule("DBP", "舒张压", "HYPERTENSION",
                "red", 110.0, null, null, null,
                "舒张压严重偏高，请立即就医"));

        // 肾功能相关规则
        addRule(createRule("CREA", "肌酐", "CHRONIC_KIDNEY",
                "orange", 133.0, null, null, null,
                "肾功能异常，建议肾内科就诊"));
        addRule(createRule("UREA", "尿素氮", "CHRONIC_KIDNEY",
                "orange", 8.2, null, null, null,
                "尿素氮偏高，建议检查肾功能"));

        // 电解质相关规则
        addRule(createRule("K", "血钾", "CHRONIC_KIDNEY",
                "red", 6.0, null, null, null,
                "高钾血症风险，请立即就医"));
        addRule(createRule("K", "血钾", "CHRONIC_KIDNEY",
                "red", null, null, 3.5, null,
                "低钾血症，请及时就医"));

        // 肝功能相关规则
        addRule(createRule("ALT", "谷丙转氨酶", "LIVER",
                "orange", 80.0, 200.0, null, null,
                "肝功能异常，建议进一步检查"));
        addRule(createRule("ALT", "谷丙转氨酶", "LIVER",
                "red", 200.0, null, null, null,
                "肝功能严重异常，请立即就医"));

        addRule(createRule("AST", "谷草转氨酶", "LIVER",
                "orange", 80.0, 200.0, null, null,
                "肝功能异常，建议进一步检查"));

        // 血脂相关规则
        addRule(createRule("TC", "总胆固醇", "LIPID",
                "yellow", 5.7, 6.2, null, null,
                "总胆固醇偏高，建议控制饮食"));
        addRule(createRule("TC", "总胆固醇", "LIPID",
                "orange", 6.2, null, null, null,
                "总胆固醇明显偏高，建议就医"));

        addRule(createRule("TG", "甘油三酯", "LIPID",
                "yellow", 1.7, 2.3, null, null,
                "甘油三酯偏高，建议控制饮食"));
        addRule(createRule("TG", "甘油三酯", "LIPID",
                "orange", 2.3, null, null, null,
                "甘油三酯明显偏高，建议就医"));

        // 心肌损伤标志物
        addRule(createRule("CKMB", "肌酸激酶同工酶", "CORONARY",
                "red", 25.0, null, null, null,
                "心肌损伤标志物升高，请立即就医"));

        addRule(createRule("TNI", "肌钙蛋白I", "CORONARY",
                "red", 0.04, null, null, null,
                "心肌损伤标志物升高，请立即就医"));

        // 血常规异常规则
        addRule(createRule("WBC", "白细胞", "BLOOD",
                "yellow", 10.0, 15.0, null, null,
                "白细胞升高，可能存在感染"));
        addRule(createRule("WBC", "白细胞", "BLOOD",
                "orange", 15.0, null, null, null,
                "白细胞明显升高，请及时就医"));
        addRule(createRule("WBC", "白细胞", "BLOOD",
                "red", null, null, 3.5, null,
                "白细胞降低，请及时就医"));

        addRule(createRule("PLT", "血小板", "BLOOD",
                "red", null, null, 100.0, null,
                "血小板降低，请及时就医"));

        addRule(createRule("HGB", "血红蛋白", "BLOOD",
                "orange", null, null, 90.0, 120.0,
                "血红蛋白偏低，可能存在贫血"));

        log.info("加载默认检验预警规则完成");
    }

    /**
     * 创建规则
     */
    private LabAlertRule createRule(String itemCode, String itemName, String diseaseType,
                                      String alertLevel, Double lowThresholdOrange,
                                      Double lowThresholdYellow, Double highThresholdYellow,
                                      Double highThresholdOrange, String message) {
        LabAlertRule rule = new LabAlertRule();
        rule.setItemCode(itemCode);
        rule.setItemName(itemName);
        rule.setDiseaseType(diseaseType);
        rule.setAlertLevel(alertLevel);
        rule.setLowThresholdOrange(lowThresholdOrange);
        rule.setLowThresholdYellow(lowThresholdYellow);
        rule.setHighThresholdYellow(highThresholdYellow);
        rule.setHighThresholdOrange(highThresholdOrange);
        rule.setMessage(message);
        rule.setEnabled(true);
        return rule;
    }

    /**
     * 添加规则
     */
    public void addRule(LabAlertRule rule) {
        ruleCache.computeIfAbsent(rule.getItemCode(), k -> new ArrayList<>()).add(rule);
    }

    /**
     * 评估检验结果，返回匹配的预警规则
     *
     * @param itemCode    检验项目编码
     * @param resultValue 检验结果值
     * @param unit        单位
     * @return 匹配的预警规则列表
     */
    public List<LabAlertRule> evaluate(String itemCode, double resultValue, String unit) {
        List<LabAlertRule> matchedRules = new ArrayList<>();
        List<LabAlertRule> rules = ruleCache.get(itemCode);

        if (rules == null || rules.isEmpty()) {
            return matchedRules;
        }

        for (LabAlertRule rule : rules) {
            if (!rule.isEnabled()) {
                continue;
            }

            if (isMatch(rule, resultValue)) {
                matchedRules.add(rule);
            }
        }

        return matchedRules;
    }

    /**
     * 判断规则是否匹配
     */
    private boolean isMatch(LabAlertRule rule, double value) {
        return switch (rule.getAlertLevel()) {
            case "red" -> isRedAlert(rule, value);
            case "orange" -> isOrangeAlert(rule, value);
            case "yellow" -> isYellowAlert(rule, value);
            default -> false;
        };
    }

    /**
     * 判断是否为红色预警
     */
    private boolean isRedAlert(LabAlertRule rule, double value) {
        // 高于红色高阈值
        if (rule.getHighThresholdOrange() != null && value > rule.getHighThresholdOrange()) {
            return true;
        }
        // 低于红色低阈值
        if (rule.getLowThresholdOrange() != null && value < rule.getLowThresholdOrange()) {
            return true;
        }
        return false;
    }

    /**
     * 判断是否为橙色预警
     */
    private boolean isOrangeAlert(LabAlertRule rule, double value) {
        // 高于橙色高阈值但低于红色
        if (rule.getHighThresholdYellow() != null && rule.getHighThresholdOrange() != null) {
            if (value > rule.getHighThresholdYellow() && value <= rule.getHighThresholdOrange()) {
                return true;
            }
        }
        // 低于橙色低阈值但高于红色
        if (rule.getLowThresholdYellow() != null && rule.getLowThresholdOrange() != null) {
            if (value < rule.getLowThresholdYellow() && value >= rule.getLowThresholdOrange()) {
                return true;
            }
        }
        // 只有橙色阈值
        if (rule.getHighThresholdOrange() != null && value > rule.getHighThresholdOrange()) {
            return true;
        }
        if (rule.getLowThresholdOrange() != null && value < rule.getLowThresholdOrange()) {
            return true;
        }
        return false;
    }

    /**
     * 判断是否为黄色预警
     */
    private boolean isYellowAlert(LabAlertRule rule, double value) {
        if (rule.getHighThresholdYellow() != null && value > rule.getHighThresholdYellow()) {
            return true;
        }
        if (rule.getLowThresholdYellow() != null && value < rule.getLowThresholdYellow()) {
            return true;
        }
        return false;
    }

    /**
     * 获取所有规则
     */
    public Map<String, List<LabAlertRule>> getAllRules() {
        return new ConcurrentHashMap<>(ruleCache);
    }

    /**
     * 获取指定检验项目的规则
     */
    public List<LabAlertRule> getRulesByItemCode(String itemCode) {
        return ruleCache.getOrDefault(itemCode, new ArrayList<>());
    }

    /**
     * 重新加载规则
     */
    public void reloadRules() {
        ruleCache.clear();
        loadRules();
        log.info("重新加载检验预警规则完成");
    }

    /**
     * 检验预警规则
     */
    public static class LabAlertRule {
        private String itemCode;
        private String itemName;
        private String diseaseType;
        private String alertLevel; // red, orange, yellow
        private Double lowThresholdYellow;
        private Double lowThresholdOrange;
        private Double highThresholdYellow;
        private Double highThresholdOrange;
        private String message;
        private boolean enabled;

        // Getters and Setters
        public String getItemCode() {
            return itemCode;
        }

        public void setItemCode(String itemCode) {
            this.itemCode = itemCode;
        }

        public String getItemName() {
            return itemName;
        }

        public void setItemName(String itemName) {
            this.itemName = itemName;
        }

        public String getDiseaseType() {
            return diseaseType;
        }

        public void setDiseaseType(String diseaseType) {
            this.diseaseType = diseaseType;
        }

        public String getAlertLevel() {
            return alertLevel;
        }

        public void setAlertLevel(String alertLevel) {
            this.alertLevel = alertLevel;
        }

        public Double getLowThresholdYellow() {
            return lowThresholdYellow;
        }

        public void setLowThresholdYellow(Double lowThresholdYellow) {
            this.lowThresholdYellow = lowThresholdYellow;
        }

        public Double getLowThresholdOrange() {
            return lowThresholdOrange;
        }

        public void setLowThresholdOrange(Double lowThresholdOrange) {
            this.lowThresholdOrange = lowThresholdOrange;
        }

        public Double getHighThresholdYellow() {
            return highThresholdYellow;
        }

        public void setHighThresholdYellow(Double highThresholdYellow) {
            this.highThresholdYellow = highThresholdYellow;
        }

        public Double getHighThresholdOrange() {
            return highThresholdOrange;
        }

        public void setHighThresholdOrange(Double highThresholdOrange) {
            this.highThresholdOrange = highThresholdOrange;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
