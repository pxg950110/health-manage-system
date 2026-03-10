package com.health.datacenter.data.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 慢病自动建档规则配置
 * 定义7大慢病的ICD-10编码范围和匹配规则
 */
@Component
@Getter
public class ChronicDiseaseRuleConfig {

    /**
     * 慢病类型枚举
     */
    public enum ChronicDiseaseType {
        HYPERTENSION("HYPERTENSION", "高血压", "I10-I15"),
        DIABETES("DIABETES", "糖尿病", "E10-E14"),
        CORONARY_HEART_DISEASE("CORONARY_HEART_DISEASE", "冠心病", "I20-I25"),
        STROKE("STROKE", "脑卒中", "I60-I69"),
        COPD("COPD", "慢性阻塞性肺疾病", "J40-J47"),
        MALIGNANT_TUMOR("MALIGNANT_TUMOR", "恶性肿瘤", "C00-C97"),
        CHRONIC_KIDNEY_DISEASE("CHRONIC_KIDNEY_DISEASE", "慢性肾病", "N18-N19");

        private final String code;
        private final String name;
        private final String icdRange;

        ChronicDiseaseType(String code, String name, String icdRange) {
            this.code = code;
            this.name = name;
            this.icdRange = icdRange;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public String getIcdRange() {
            return icdRange;
        }
    }

    /**
     * ICD-10编码范围规则
     * Key: 慢病类型编码, Value: ICD-10编码前缀列表
     */
    private final Map<String, Set<String>> icdRangeRules;

    /**
     * 构造函数，初始化规则配置
     */
    public ChronicDiseaseRuleConfig() {
        this.icdRangeRules = new HashMap<>();
        initializeRules();
    }

    /**
     * 初始化慢病规则
     */
    private void initializeRules() {
        // 高血压: I10-I15
        icdRangeRules.put(ChronicDiseaseType.HYPERTENSION.getCode(), Set.of(
                "I10", "I11", "I12", "I13", "I14", "I15"
        ));

        // 糖尿病: E10-E14
        icdRangeRules.put(ChronicDiseaseType.DIABETES.getCode(), Set.of(
                "E10", "E11", "E12", "E13", "E14"
        ));

        // 冠心病: I20-I25
        icdRangeRules.put(ChronicDiseaseType.CORONARY_HEART_DISEASE.getCode(), Set.of(
                "I20", "I21", "I22", "I23", "I24", "I25"
        ));

        // 脑卒中: I60-I69
        icdRangeRules.put(ChronicDiseaseType.STROKE.getCode(), Set.of(
                "I60", "I61", "I62", "I63", "I64", "I65", "I66", "I67", "I68", "I69"
        ));

        // 慢阻肺: J40-J47
        icdRangeRules.put(ChronicDiseaseType.COPD.getCode(), Set.of(
                "J40", "J41", "J42", "J43", "J44", "J45", "J46", "J47"
        ));

        // 恶性肿瘤: C00-C97
        icdRangeRules.put(ChronicDiseaseType.MALIGNANT_TUMOR.getCode(), Set.of(
                "C00", "C01", "C02", "C03", "C04", "C05", "C06", "C07", "C08", "C09",
                "C10", "C11", "C12", "C13", "C14", "C15", "C16", "C17", "C18", "C19",
                "C20", "C21", "C22", "C23", "C24", "C25", "C26", "C27", "C28", "C29",
                "C30", "C31", "C32", "C33", "C34", "C35", "C36", "C37", "C38", "C39",
                "C40", "C41", "C42", "C43", "C44", "C45", "C46", "C47", "C48", "C49",
                "C50", "C51", "C52", "C53", "C54", "C55", "C56", "C57", "C58", "C59",
                "C60", "C61", "C62", "C63", "C64", "C65", "C66", "C67", "C68", "C69",
                "C70", "C71", "C72", "C73", "C74", "C75", "C76", "C77", "C78", "C79",
                "C80", "C81", "C82", "C83", "C84", "C85", "C86", "C87", "C88", "C89",
                "C90", "C91", "C92", "C93", "C94", "C95", "C96", "C97"
        ));

        // 慢性肾病: N18-N19
        icdRangeRules.put(ChronicDiseaseType.CHRONIC_KIDNEY_DISEASE.getCode(), Set.of(
                "N18", "N19"
        ));
    }

    /**
     * 根据ICD编码匹配慢病类型
     *
     * @param icdCode ICD-10编码
     * @return 匹配的慢病类型列表，如果没有匹配则返回空列表
     */
    public List<ChronicDiseaseMatchResult> matchChronicDisease(String icdCode) {
        if (icdCode == null || icdCode.isEmpty()) {
            return Collections.emptyList();
        }

        // 提取ICD编码的前3位（字母+2位数字）
        String prefix = extractIcdPrefix(icdCode);
        if (prefix == null) {
            return Collections.emptyList();
        }

        List<ChronicDiseaseMatchResult> results = new ArrayList<>();

        for (ChronicDiseaseType type : ChronicDiseaseType.values()) {
            Set<String> ranges = icdRangeRules.get(type.getCode());
            if (ranges != null && ranges.contains(prefix)) {
                results.add(new ChronicDiseaseMatchResult(type.getCode(), type.getName(), icdCode));
            }
        }

        return results;
    }

    /**
     * 判断是否为慢病ICD编码
     *
     * @param icdCode ICD-10编码
     * @return 是否为慢病
     */
    public boolean isChronicDisease(String icdCode) {
        return !matchChronicDisease(icdCode).isEmpty();
    }

    /**
     * 获取慢病类型详情
     *
     * @param typeCode 慢病类型编码
     * @return 慢病类型，如果不存在返回null
     */
    public ChronicDiseaseType getChronicDiseaseType(String typeCode) {
        for (ChronicDiseaseType type : ChronicDiseaseType.values()) {
            if (type.getCode().equals(typeCode)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 提取ICD编码前缀（字母+2位数字）
     *
     * @param icdCode 完整ICD编码
     * @return ICD前缀，如果格式无效返回null
     */
    private String extractIcdPrefix(String icdCode) {
        if (icdCode == null || icdCode.length() < 3) {
            return null;
        }

        // 移除可能的点和空格
        String normalizedCode = icdCode.toUpperCase().replace(".", "").trim();

        if (normalizedCode.length() < 3) {
            return null;
        }

        // 验证格式：字母开头 + 数字
        char firstChar = normalizedCode.charAt(0);
        if (!Character.isLetter(firstChar)) {
            return null;
        }

        String prefix = normalizedCode.substring(0, 3);
        char secondChar = prefix.charAt(1);
        char thirdChar = prefix.charAt(2);

        if (!Character.isDigit(secondChar) || !Character.isDigit(thirdChar)) {
            return null;
        }

        return prefix;
    }

    /**
     * 获取所有慢病类型
     *
     * @return 慢病类型列表
     */
    public List<ChronicDiseaseTypeInfo> getAllChronicDiseaseTypes() {
        List<ChronicDiseaseTypeInfo> types = new ArrayList<>();
        for (ChronicDiseaseType type : ChronicDiseaseType.values()) {
            types.add(new ChronicDiseaseTypeInfo(type.getCode(), type.getName(), type.getIcdRange()));
        }
        return types;
    }

    /**
     * 慢病匹配结果
     */
    @Getter
    public static class ChronicDiseaseMatchResult {
        private final String typeCode;
        private final String typeName;
        private final String matchedIcdCode;

        public ChronicDiseaseMatchResult(String typeCode, String typeName, String matchedIcdCode) {
            this.typeCode = typeCode;
            this.typeName = typeName;
            this.matchedIcdCode = matchedIcdCode;
        }
    }

    /**
     * 慢病类型信息
     */
    @Getter
    public static class ChronicDiseaseTypeInfo {
        private final String code;
        private final String name;
        private final String icdRange;

        public ChronicDiseaseTypeInfo(String code, String name, String icdRange) {
            this.code = code;
            this.name = name;
            this.icdRange = icdRange;
        }
    }
}
