package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.DiseaseType;
import com.health.usercenter.management.repository.DiseaseTypeRepository;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ICD编码匹配器组件
 * <p>
 * 负责慢病ICD编码范围配置、编码匹配逻辑和疾病类型映射
 * </p>
 * <p>
 * 支持的慢病类型及其ICD编码范围：
 * <ul>
 *   <li>高血压 (HYPERTENSION): I10-I15</li>
 *   <li>糖尿病 (DIABETES): E10-E14</li>
 *   <li>冠心病 (CORONARY_DISEASE): I20-I25</li>
 *   <li>脑卒中 (STROKE): I60-I69</li>
 *   <li>慢性阻塞性肺疾病 (COPD): J40-J47</li>
 *   <li>慢性肾病 (CHRONIC_KIDNEY_DISEASE): N18-N19</li>
 *   <li>慢性肝病 (CHRONIC_LIVER_DISEASE): K70-K77</li>
 *   <li>恶性肿瘤 (MALIGNANT_TUMOR): C00-C97</li>
 *   <li>精神疾病 (MENTAL_DISORDER): F00-F99</li>
 *   <li>结核病 (TUBERCULOSIS): A15-A19</li>
 * </ul>
 * </p>
 *
 * @author Health Management System
 * @since 1.0.0
 */
@Slf4j
@Component
public class IcdCodeMatcher {

    /**
     * 慢病类型枚举
     */
    @Getter
    public enum ChronicDiseaseType {
        /**
         * 高血压
         */
        HYPERTENSION("高血压", "I10", "I15", 30),
        /**
         * 糖尿病
         */
        DIABETES("糖尿病", "E10", "E14", 30),
        /**
         * 冠心病
         */
        CORONARY_DISEASE("冠心病", "I20", "I25", 30),
        /**
         * 脑卒中
         */
        STROKE("脑卒中", "I60", "I69", 30),
        /**
         * 慢性阻塞性肺疾病
         */
        COPD("慢性阻塞性肺疾病", "J40", "J47", 60),
        /**
         * 慢性肾病
         */
        CHRONIC_KIDNEY_DISEASE("慢性肾病", "N18", "N19", 90),
        /**
         * 慢性肝病
         */
        CHRONIC_LIVER_DISEASE("慢性肝病", "K70", "K77", 90),
        /**
         * 恶性肿瘤
         */
        MALIGNANT_TUMOR("恶性肿瘤", "C00", "C97", 30),
        /**
         * 精神疾病
         */
        MENTAL_DISORDER("精神疾病", "F00", "F99", 30),
        /**
         * 结核病
         */
        TUBERCULOSIS("结核病", "A15", "A19", 30);

        /**
         * 中文名称
         */
        private final String chineseName;

        /**
         * ICD编码起始范围（包含）
         */
        private final String icdStart;

        /**
         * ICD编码结束范围（包含）
         */
        private final String icdEnd;

        /**
         * 默认随访频率（天）
         */
        private final Integer defaultFollowUpDays;

        ChronicDiseaseType(String chineseName, String icdStart, String icdEnd, Integer defaultFollowUpDays) {
            this.chineseName = chineseName;
            this.icdStart = icdStart;
            this.icdEnd = icdEnd;
            this.defaultFollowUpDays = defaultFollowUpDays;
        }

        /**
         * 获取中文名称
         *
         * @return 中文名称
         */
        public String getChineseName() {
            return chineseName;
        }

        /**
         * 获取ICD编码起始范围
         *
         * @return ICD编码起始范围
         */
        public String getIcdStart() {
            return icdStart;
        }

        /**
         * 获取ICD编码结束范围
         *
         * @return ICD编码结束范围
         */
        public String getIcdEnd() {
            return icdEnd;
        }

        /**
         * 获取默认随访频率
         *
         * @return 默认随访频率（天）
         */
        public Integer getDefaultFollowUpDays() {
            return defaultFollowUpDays;
        }
    }

    /**
     * ICD编码范围配置
     * <p>
     * Key: 慢病类型分类<br>
     * Value: ICD编码范围列表
     * </p>
     */
    private final Map<String, List<IcdRange>> icdRangeMap = new ConcurrentHashMap<>();

    /**
     * 精确ICD编码映射
     * <p>
     * Key: ICD编码<br>
     * Value: 慢病类型
     * </p>
     */
    private final Map<String, String> exactCodeMap = new ConcurrentHashMap<>();

    /**
     * 疾病类型仓库
     */
    private final DiseaseTypeRepository diseaseTypeRepository;

    /**
     * 最后加载时间
     */
    private volatile long lastLoadTime = 0;

    /**
     * 配置刷新间隔（毫秒）
     */
    private static final long RELOAD_INTERVAL = 300000; // 5分钟

    /**
     * 构造函数，初始化默认ICD编码范围配置
     *
     * @param diseaseTypeRepository 疾病类型仓库
     */
    public IcdCodeMatcher(DiseaseTypeRepository diseaseTypeRepository) {
        this.diseaseTypeRepository = diseaseTypeRepository;
        initializeDefaultRanges();
        // 延迟加载：使用 @PostConstruct 在 Bean 完全初始化后加载
    }

    /**
     * Bean 初始化后从数据库加载ICD编码配置
     */
    @PostConstruct
    public void init() {
        loadFromDatabase();
    }

    /**
     * 初始化默认ICD编码范围配置
     */
    private void initializeDefaultRanges() {
        // 高血压 I10-I15
        addRange("HYPERTENSION", "I10", "I15");
        // 糖尿病 E10-E14
        addRange("DIABETES", "E10", "E14");
        // 冠心病 I20-I25
        addRange("CORONARY_DISEASE", "I20", "I25");
        // 脑卒中 I60-I69
        addRange("STROKE", "I60", "I69");
        // 慢性阻塞性肺疾病 J40-J47
        addRange("COPD", "J40", "J47");
        // 慢性肾病 N18-N19
        addRange("CHRONIC_KIDNEY_DISEASE", "N18", "N19");
        // 慢性肝病 K70-K77
        addRange("CHRONIC_LIVER_DISEASE", "K70", "K77");
        // 恶性肿瘤 C00-C97
        addRange("MALIGNANT_TUMOR", "C00", "C97");
        // 精神疾病 F00-F99
        addRange("MENTAL_DISORDER", "F00", "F99");
        // 结核病 A15-A19
        addRange("TUBERCULOSIS", "A15", "A19");

        log.info("初始化默认ICD编码范围配置完成，共{}种慢病类型",
                ChronicDiseaseType.values().length);
    }

    /**
     * 从数据库加载ICD编码配置
     */
    private void loadFromDatabase() {
        try {
            List<DiseaseType> diseaseTypes = diseaseTypeRepository.findAll();
            for (DiseaseType dt : diseaseTypes) {
                if (dt.getIcdCode() != null && dt.getCategory() != null) {
                    // 将数据库中的ICD编码添加到精确映射
                    exactCodeMap.put(dt.getIcdCode(), dt.getCategory());
                }
            }
            lastLoadTime = System.currentTimeMillis();
            log.info("从数据库加载ICD编码配置完成，共{}条", diseaseTypes.size());
        } catch (Exception e) {
            log.warn("从数据库加载ICD编码配置失败: {}", e.getMessage());
        }
    }

    /**
     * 添加ICD编码范围
     *
     * @param category 慢病类型分类
     * @param start    起始编码（包含）
     * @param end      结束编码（包含）
     */
    public void addRange(String category, String start, String end) {
        icdRangeMap.computeIfAbsent(category, k -> new ArrayList<>())
                .add(new IcdRange(start, end));
        log.debug("添加ICD编码范围: {} - {} -> {}", start, end, category);
    }

    /**
     * 添加精确ICD编码映射
     *
     * @param icdCode  ICD编码
     * @param category 慢病类型分类
     */
    public void addExactMapping(String icdCode, String category) {
        exactCodeMap.put(icdCode, category);
        log.debug("添加ICD编码精确映射: {} -> {}", icdCode, category);
    }

    /**
     * 判断ICD编码是否为慢病诊断
     *
     * @param icdCode ICD编码
     * @return 是否为慢病诊断
     */
    public boolean isChronicDisease(String icdCode) {
        if (icdCode == null || icdCode.trim().isEmpty()) {
            return false;
        }

        String normalizedCode = normalizeIcdCode(icdCode);

        // 先检查精确映射
        if (exactCodeMap.containsKey(normalizedCode)) {
            return true;
        }

        // 检查范围匹配
        for (Map.Entry<String, List<IcdRange>> entry : icdRangeMap.entrySet()) {
            for (IcdRange range : entry.getValue()) {
                if (isInRange(normalizedCode, range.start, range.end)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 根据ICD编码匹配慢病类型
     *
     * @param icdCode ICD编码
     * @return 慢病类型分类，如果不匹配则返回null
     */
    public String matchDiseaseType(String icdCode) {
        if (icdCode == null || icdCode.trim().isEmpty()) {
            return null;
        }

        String normalizedCode = normalizeIcdCode(icdCode);

        // 先检查精确映射
        String exactMatch = exactCodeMap.get(normalizedCode);
        if (exactMatch != null) {
            return exactMatch;
        }

        // 检查范围匹配
        for (Map.Entry<String, List<IcdRange>> entry : icdRangeMap.entrySet()) {
            for (IcdRange range : entry.getValue()) {
                if (isInRange(normalizedCode, range.start, range.end)) {
                    return entry.getKey();
                }
            }
        }

        return null;
    }

    /**
     * 根据ICD编码获取慢病类型枚举
     *
     * @param icdCode ICD编码
     * @return 慢病类型枚举，如果不匹配则返回null
     */
    public ChronicDiseaseType getChronicDiseaseType(String icdCode) {
        String category = matchDiseaseType(icdCode);
        if (category == null) {
            return null;
        }

        try {
            return ChronicDiseaseType.valueOf(category);
        } catch (IllegalArgumentException e) {
            log.warn("未找到对应的慢病类型枚举: {}", category);
            return null;
        }
    }

    /**
     * 根据ICD编码获取慢病类型中文名称
     *
     * @param icdCode ICD编码
     * @return 中文名称，如果不匹配则返回null
     */
    public String getChronicDiseaseName(String icdCode) {
        ChronicDiseaseType type = getChronicDiseaseType(icdCode);
        return type != null ? type.getChineseName() : null;
    }

    /**
     * 根据ICD编码获取默认随访频率
     *
     * @param icdCode ICD编码
     * @return 随访频率（天），如果不匹配则返回null
     */
    public Integer getDefaultFollowUpDays(String icdCode) {
        ChronicDiseaseType type = getChronicDiseaseType(icdCode);
        return type != null ? type.getDefaultFollowUpDays() : null;
    }

    /**
     * 获取所有支持的慢病类型
     *
     * @return 慢病类型列表
     */
    public List<ChronicDiseaseTypeInfo> getAllChronicTypes() {
        List<ChronicDiseaseTypeInfo> types = new ArrayList<>();
        for (ChronicDiseaseType type : ChronicDiseaseType.values()) {
            types.add(new ChronicDiseaseTypeInfo(
                    type.name(),
                    type.getChineseName(),
                    type.getIcdStart(),
                    type.getIcdEnd(),
                    type.getDefaultFollowUpDays()
            ));
        }
        return types;
    }

    /**
     * 获取指定慢病类型的ICD编码范围
     *
     * @param category 慢病类型分类
     * @return ICD编码范围列表
     */
    public List<IcdRange> getIcdRanges(String category) {
        return icdRangeMap.getOrDefault(category, Collections.emptyList());
    }

    /**
     * 根据ICD编码匹配慢病类型（别名方法）
     * <p>
     * 该方法是 {@link #matchDiseaseType(String)} 的别名，保持API兼容性
     * </p>
     *
     * @param icdCode ICD编码
     * @return 慢病类型分类，如果不匹配则返回null
     */
    public String matchChronicType(String icdCode) {
        return matchDiseaseType(icdCode);
    }

    /**
     * 规范化ICD编码
     * <p>
     * 去除空格，转为大写
     * </p>
     *
     * @param icdCode 原始ICD编码
     * @return 规范化后的ICD编码
     */
    private String normalizeIcdCode(String icdCode) {
        if (icdCode == null) {
            return "";
        }
        return icdCode.trim().toUpperCase().replaceAll("\\s+", "");
    }

    /**
     * 判断ICD编码是否在指定范围内
     *
     * @param code  ICD编码
     * @param start 起始编码
     * @param end   结束编码
     * @return 是否在范围内
     */
    private boolean isInRange(String code, String start, String end) {
        if (code.length() < 3) {
            return false;
        }

        // 取编码的前3位进行比较
        String codePrefix = code.substring(0, 3);
        String startPrefix = start.length() >= 3 ? start.substring(0, 3) : start;
        String endPrefix = end.length() >= 3 ? end.substring(0, 3) : end;

        try {
            // 提取字母和数字部分进行比较
            String codeLetter = codePrefix.replaceAll("[0-9]", "");
            String codeNumber = codePrefix.replaceAll("[A-Z]", "");

            String startLetter = startPrefix.replaceAll("[0-9]", "");
            String startNumber = startPrefix.replaceAll("[A-Z]", "");

            String endLetter = endPrefix.replaceAll("[0-9]", "");
            String endNumber = endPrefix.replaceAll("[A-Z]", "");

            // 字母必须相同
            if (!codeLetter.equals(startLetter) || !startLetter.equals(endLetter)) {
                return false;
            }

            // 数字比较
            if (codeNumber.isEmpty() || startNumber.isEmpty() || endNumber.isEmpty()) {
                return false;
            }

            try {
                int codeNum = Integer.parseInt(codeNumber);
                int startNum = Integer.parseInt(startNumber);
                int endNum = Integer.parseInt(endNumber);

                return codeNum >= startNum && codeNum <= endNum;
            } catch (NumberFormatException e) {
                return false;
            }
        } catch (Exception e) {
            log.debug("ICD编码范围比较失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 刷新配置
     * <p>
     * 从数据库重新加载ICD编码配置
     * </p>
     */
    public void reload() {
        log.info("开始刷新ICD编码配置...");
        exactCodeMap.clear();
        loadFromDatabase();
        log.info("ICD编码配置刷新完成");
    }

    /**
     * 检查是否需要刷新配置
     *
     * @return 是否需要刷新
     */
    public boolean needsReload() {
        return System.currentTimeMillis() - lastLoadTime > RELOAD_INTERVAL;
    }

    /**
     * ICD编码范围
     */
    @Getter
    public static class IcdRange {
        /**
         * 起始编码
         */
        private final String start;

        /**
         * 结束编码
         */
        private final String end;

        public IcdRange(String start, String end) {
            this.start = start;
            this.end = end;
        }
    }

    /**
     * 慢病类型信息
     */
    @Getter
    public static class ChronicDiseaseTypeInfo {
        /**
         * 类型编码
         */
        private final String code;

        /**
         * 中文名称
         */
        private final String chineseName;

        /**
         * ICD起始编码
         */
        private final String icdStart;

        /**
         * ICD结束编码
         */
        private final String icdEnd;

        /**
         * 默认随访频率（天）
         */
        private final Integer defaultFollowUpDays;

        public ChronicDiseaseTypeInfo(String code, String chineseName,
                                       String icdStart, String icdEnd, Integer defaultFollowUpDays) {
            this.code = code;
            this.chineseName = chineseName;
            this.icdStart = icdStart;
            this.icdEnd = icdEnd;
            this.defaultFollowUpDays = defaultFollowUpDays;
        }
    }
}

