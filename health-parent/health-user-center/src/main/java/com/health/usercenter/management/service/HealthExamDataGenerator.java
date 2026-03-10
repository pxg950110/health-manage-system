package com.health.usercenter.management.service;

import com.health.usercenter.management.controller.HealthExamDataController.ExamStatistics;
import com.health.usercenter.management.controller.HealthExamDataController.HistoricalGenerationResult;
import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 体检检验数据生成服务
 * 用于生成模拟的检查和检验数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthExamDataGenerator {

    private final HealthExamRepository healthExamRepository;
    private final HealthExamLabResultRepository labResultRepository;
    private final HealthExamExamResultRepository examResultRepository;
    private final DictLabItemRepository dictLabItemRepository;
    private final DictExamItemRepository dictExamItemRepository;
    private final PatientRepository patientRepository;

    /**
     * 为患者生成完整的体检数据（检验+检查）
     */
    @Transactional
    public HealthExam generateFullHealthExam(Long patientId, LocalDate examDate) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("患者不存在"));

        // 创建体检主记录
        HealthExam exam = createHealthExam(patient, examDate);
        exam = healthExamRepository.save(exam);

        // 生成检验结果
        generateLabResults(exam, patient);

        // 生成检查结果
        generateExamResults(exam, patient);

        log.info("为患者 {} 生成完整体检数据，体检编号: {}", patient.getName(), exam.getExamNo());
        return exam;
    }

    /**
     * 创建体检主记录
     */
    private HealthExam createHealthExam(Patient patient, LocalDate examDate) {
        HealthExam exam = new HealthExam();
        exam.setExamNo(generateExamNo());
        exam.setPatientId(patient.getId());
        exam.setEmpiId(patient.getId()); // Using patient ID as empiId for now
        exam.setExamType("常规体检");
        exam.setExamDate(examDate);
        exam.setExamOrg("健康管理中心");
        exam.setExamOrgCode("JKZX001");
        exam.setExaminer("AI系统生成");
        exam.setStatus("completed");

        // 计算总分和健康评估
        int age = calculateAge(patient.getBirthDate(), examDate);
        int healthScore = calculateHealthScore(age);
        exam.setTotalScore(BigDecimal.valueOf(healthScore));
        exam.setHealthAssessment(generateHealthAssessment(age));
        exam.setSuggestions("建议定期复查，保持健康生活方式。");

        return exam;
    }

    /**
     * 生成检验结果（血常规、生化、尿常规等）
     */
    private void generateLabResults(HealthExam exam, Patient patient) {
        List<HealthExamLabResult> results = new ArrayList<>();

        // 血常规
        results.addAll(createBloodRoutineResults(exam));

        // 生化全项
        results.addAll(createBiochemistryResults(exam));

        // 尿常规
        results.addAll(createUrineRoutineResults(exam));

        // 血脂
        results.addAll(createLipidProfileResults(exam));

        // 肝功能
        results.addAll(createLiverFunctionResults(exam));

        // 肾功能
        results.addAll(createKidneyFunctionResults(exam));

        // 血糖
        results.addAll(createGlucoseResults(exam));

        labResultRepository.saveAll(results);
        log.info("生成检验结果: {} 条", results.size());
    }

    /**
     * 生成血常规结果
     */
    private List<HealthExamLabResult> createBloodRoutineResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 1;
        int age = calculateAgeFromExam(exam);

        // 白细胞 WBC - 老年人可能略高
        double wbcMax = age > 60 ? 11.0 : 10.0;
        results.add(createLabResult(exam, "血常规", "白细胞计数", "WBC",
            getRandomValue(4.0, wbcMax), "10^9/L", 4.0, 10.0, sortOrder++));

        // 红细胞 RBC
        results.add(createLabResult(exam, "血常规", "红细胞计数", "RBC",
            getRandomValue(4.0, 5.5), "10^12/L", 4.0, 5.5, sortOrder++));

        // 血红蛋白 HGB - 女性可能偏低，老年人可能偏低
        double hgbMin = 110; // 略低于正常值以产生可能的异常
        double hgbMax = 165;
        results.add(createLabResult(exam, "血常规", "血红蛋白", "HGB",
            getRandomValue(hgbMin, hgbMax), "g/L", 120, 160, sortOrder++));

        // 血小板 PLT
        results.add(createLabResult(exam, "血常规", "血小板计数", "PLT",
            getRandomValue(100, 320), "10^9/L", 100, 300, sortOrder++));

        // 中性粒细胞百分比
        results.add(createLabResult(exam, "血常规", "中性粒细胞百分比", "N%",
            getRandomValue(40, 70), "%", 50, 70, sortOrder++));

        // 淋巴细胞百分比
        results.add(createLabResult(exam, "血常规", "淋巴细胞百分比", "L%",
            getRandomValue(20, 40), "%", 20, 40, sortOrder++));

        return results;
    }

    /**
     * 生成生化全项结果
     */
    private List<HealthExamLabResult> createBiochemistryResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 100;

        // 谷丙转氨酶 ALT
        results.add(createLabResult(exam, "生化", "丙氨酸转氨酶", "ALT",
            getRandomValue(10, 50), "U/L", 0, 40, sortOrder++));

        // 谷草转氨酶 AST
        results.add(createLabResult(exam, "生化", "天门冬氨酸转氨酶", "AST",
            getRandomValue(15, 45), "U/L", 0, 37, sortOrder++));

        // 总胆红素 TBIL
        results.add(createLabResult(exam, "生化", "总胆红素", "TBIL",
            getRandomValue(5, 25), "μmol/L", 5, 21, sortOrder++));

        // 直接胆红素 DBIL
        results.add(createLabResult(exam, "生化", "直接胆红素", "DBIL",
            getRandomValue(0, 8), "μmol/L", 0, 8, sortOrder++));

        // 尿素氮 BUN
        results.add(createLabResult(exam, "生化", "尿素氮", "BUN",
            getRandomValue(3.0, 7.5), "mmol/L", 2.9, 8.2, sortOrder++));

        // 肌酐 Cr
        results.add(createLabResult(exam, "生化", "肌酐", "Cr",
            getRandomValue(50, 110), "μmol/L", 57, 111, sortOrder++));

        // 尿酸 UA
        results.add(createLabResult(exam, "生化", "尿酸", "UA",
            getRandomValue(150, 420), "μmol/L", 150, 420, sortOrder++));

        // 总胆固醇 TC
        results.add(createLabResult(exam, "生化", "总胆固醇", "TC",
            getRandomValue(3.5, 6.5), "mmol/L", 3.1, 5.17, sortOrder++));

        // 甘油三酯 TG
        results.add(createLabResult(exam, "生化", "甘油三酯", "TG",
            getRandomValue(0.5, 2.3), "mmol/L", 0.56, 1.7, sortOrder++));

        // 高密度脂蛋白 HDL-C
        results.add(createLabResult(exam, "生化", "高密度脂蛋白胆固醇", "HDL-C",
            getRandomValue(0.8, 2.0), "mmol/L", 1.04, 2.0, sortOrder++));

        // 低密度脂蛋白 LDL-C
        results.add(createLabResult(exam, "生化", "低密度脂蛋白胆固醇", "LDL-C",
            getRandomValue(1.5, 3.5), "mmol/L", 0, 3.37, sortOrder++));

        // 空腹血糖 GLU
        results.add(createLabResult(exam, "生化", "空腹血糖", "GLU",
            getRandomValue(4.0, 6.5), "mmol/L", 3.9, 6.1, sortOrder++));

        return results;
    }

    /**
     * 生成尿常规结果
     */
    private List<HealthExamLabResult> createUrineRoutineResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 200;

        // 尿比重
        results.add(createLabResult(exam, "尿常规", "尿比重", "SG",
            getRandomValue(1.010, 1.025), "", 1.010, 1.025, sortOrder++));

        // 尿酸碱度
        results.add(createLabResult(exam, "尿常规", "尿酸碱度", "pH",
            getRandomValue(5.5, 7.0), "", 5.5, 7.0, sortOrder++));

        // 尿蛋白
        results.add(createLabResult(exam, "尿常规", "尿蛋白", "PRO",
            getRandomValue(0, 0.15), "g/L", 0, 0.15, sortOrder++));

        // 尿葡萄糖
        results.add(createLabResult(exam, "尿常规", "尿葡萄糖", "GLU",
            getRandomValue(0, 0.2), "mmol/L", 0, 0.2, sortOrder++));

        // 尿酮体
        results.add(createLabResult(exam, "尿常规", "尿酮体", "KET",
            getRandomValue(0, 0.5), "mmol/L", 0, 0.5, sortOrder++));

        // 尿胆红素
        results.add(createLabResult(exam, "尿常规", "尿胆红素", "BIL",
            getRandomValue(0, 17), "μmol/L", 0, 17, sortOrder++));

        // 尿红细胞
        results.add(createLabResult(exam, "尿常规", "尿红细胞", "ERY",
            getRandomValue(0, 3), "/HP", 0, 3, sortOrder++));

        // 尿白细胞
        results.add(createLabResult(exam, "尿常规", "尿白细胞", "LEU",
            getRandomValue(0, 5), "/HP", 0, 5, sortOrder++));

        return results;
    }

    /**
     * 生成血脂结果
     */
    private List<HealthExamLabResult> createLipidProfileResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 300;

        results.add(createLabResult(exam, "血脂", "总胆固醇", "TC",
            getRandomValue(3.5, 6.5), "mmol/L", 2.8, 5.17, sortOrder++));

        results.add(createLabResult(exam, "血脂", "甘油三酯", "TG",
            getRandomValue(0.5, 2.3), "mmol/L", 0.56, 1.7, sortOrder++));

        results.add(createLabResult(exam, "血脂", "高密度脂蛋白", "HDL-C",
            getRandomValue(0.8, 2.0), "mmol/L", 1.04, 2.0, sortOrder++));

        results.add(createLabResult(exam, "血脂", "低密度脂蛋白", "LDL-C",
            getRandomValue(1.5, 3.5), "mmol/L", 0, 3.37, sortOrder++));

        results.add(createLabResult(exam, "血脂", "载脂蛋白A1", "ApoA1",
            getRandomValue(100, 160), "mg/L", 110, 170, sortOrder++));

        results.add(createLabResult(exam, "血脂", "载脂蛋白B", "ApoB",
            getRandomValue(60, 110), "mg/L", 60, 110, sortOrder++));

        return results;
    }

    /**
     * 生成肝功能结果
     */
    private List<HealthExamLabResult> createLiverFunctionResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 400;

        results.add(createLabResult(exam, "肝功能", "丙氨酸转氨酶", "ALT",
            getRandomValue(10, 50), "U/L", 0, 40, sortOrder++));

        results.add(createLabResult(exam, "肝功能", "天门冬氨酸转氨酶", "AST",
            getRandomValue(15, 45), "U/L", 0, 37, sortOrder++));

        results.add(createLabResult(exam, "肝功能", "总胆红素", "TBIL",
            getRandomValue(5, 25), "μmol/L", 5, 21, sortOrder++));

        results.add(createLabResult(exam, "肝功能", "直接胆红素", "DBIL",
            getRandomValue(0, 8), "μmol/L", 0, 8, sortOrder++));

        results.add(createLabResult(exam, "肝功能", "白蛋白", "ALB",
            getRandomValue(40, 55), "g/L", 40, 55, sortOrder++));

        results.add(createLabResult(exam, "肝功能", "球蛋白", "GLB",
            getRandomValue(20, 40), "g/L", 20, 40, sortOrder++));

        results.add(createLabResult(exam, "肝功能", "白球比", "A/G",
            getRandomValue(1.2, 2.5), "", 1.2, 2.5, sortOrder++));

        return results;
    }

    /**
     * 生成肾功能结果
     */
    private List<HealthExamLabResult> createKidneyFunctionResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 500;

        results.add(createLabResult(exam, "肾功能", "尿素氮", "BUN",
            getRandomValue(3.0, 7.5), "mmol/L", 2.9, 8.2, sortOrder++));

        results.add(createLabResult(exam, "肾功能", "肌酐", "Cr",
            getRandomValue(50, 110), "μmol/L", 57, 111, sortOrder++));

        results.add(createLabResult(exam, "肾功能", "尿酸", "UA",
            getRandomValue(150, 420), "μmol/L", 150, 420, sortOrder++));

        results.add(createLabResult(exam, "肾功能", "估算肾小球滤过率", "eGFR",
            getRandomValue(80, 120), "ml/min", 90, 120, sortOrder++));

        return results;
    }

    /**
     * 生成血糖结果
     */
    private List<HealthExamLabResult> createGlucoseResults(HealthExam exam) {
        List<HealthExamLabResult> results = new ArrayList<>();
        int sortOrder = 600;

        results.add(createLabResult(exam, "血糖", "空腹血糖", "GLU",
            getRandomValue(4.0, 6.5), "mmol/L", 3.9, 6.1, sortOrder++));

        results.add(createLabResult(exam, "血糖", "糖化血红蛋白", "HbA1c",
            getRandomValue(4.0, 6.0), "%", 4.0, 6.0, sortOrder++));

        return results;
    }

    /**
     * 生成检验结果
     */
    private void generateExamResults(HealthExam exam, Patient patient) {
        List<HealthExamExamResult> results = new ArrayList<>();

        // 心电图
        results.add(createExamResult(exam, "心电", "心电图", "ECG",
            "窦性心律，正常心电图", false, null, 1));

        // 腹部B超
        results.add(createExamResult(exam, "超声", "肝胆脾B超", "ABDOMINAL_ULTRASOUND",
            "肝脏形态大小正常，包膜光滑，实质回声均匀。胆囊大小形态正常，壁不厚。胰腺形态大小正常。脾脏大小形态正常。", false, null, 2));

        // 胸部X光
        results.add(createExamResult(exam, "放射", "胸部X光", "CHEST_XRAY",
            "心影大小形态在正常范围，双肺纹理清晰，未见明显异常阴影。膈肌光滑，肋膈角锐利。", false, null, 3));

        // 血压
        results.add(createExamResult(exam, "一般检查", "血压", "BP",
            String.format("%d/%d mmHg", getRandomInt(90, 130), getRandomInt(60, 85)),
            getRandomValue(90, 130) > 120 || getRandomValue(60, 85) > 80,
            getRandomValue(90, 130) > 120 ? "血压偏高" : null, 4));

        // 身高体重
        int height = getRandomInt(155, 185);
        int weight = getRandomInt(50, 90);
        double bmi = weight / Math.pow(height / 100.0, 2);
        results.add(createExamResult(exam, "一般检查", "身高", "HEIGHT",
            String.format("%d cm", height), false, null, 5));
        results.add(createExamResult(exam, "一般检查", "体重", "WEIGHT",
            String.format("%d kg", weight), bmi > 25, bmi > 25 ? "体重偏胖" : null, 6));

        // 视力
        results.add(createExamResult(exam, "一般检查", "左眼视力", "VISION_L",
            String.valueOf(getRandomInt(4, 5)), getRandomInt(4, 5) < 5, "视力异常", 7));
        results.add(createExamResult(exam, "一般检查", "右眼视力", "VISION_R",
            String.valueOf(getRandomInt(4, 5)), getRandomInt(4, 5) < 5, "视力异常", 8));

        examResultRepository.saveAll(results);
        log.info("生成检查结果: {} 条", results.size());
    }

    /**
     * 创建检验结果记录
     */
    private HealthExamLabResult createLabResult(HealthExam exam, String category,
                                                   String itemName, String itemCode,
                                                   double value, String unit,
                                                   double refMin, double refMax,
                                                   int sortOrder) {
        HealthExamLabResult result = new HealthExamLabResult();
        result.setExamId(exam.getId());
        result.setLabCategory(category);
        result.setLabItemName(itemName);
        result.setLabItemCode(itemCode);
        result.setResult(String.valueOf(value));
        result.setResultUnit(unit);
        result.setRefRangeLow(BigDecimal.valueOf(refMin));
        result.setRefRangeHigh(BigDecimal.valueOf(refMax));
        result.setIsAbnormal(value < refMin || value > refMax);
        result.setAbnormalFlag(value < refMin ? "low" : (value > refMax ? "high" : ""));
        result.setDescription(value < refMin ? "低于正常范围" : (value > refMax ? "高于正常范围" : "正常"));
        return result;
    }

    /**
     * 创建检查结果记录
     */
    private HealthExamExamResult createExamResult(HealthExam exam, String category,
                                                    String itemName, String itemCode,
                                                    String resultValue, boolean isAbnormal,
                                                    String comment, int sortOrder) {
        HealthExamExamResult result = new HealthExamExamResult();
        result.setExamId(exam.getId());
        result.setExamCategory(category);
        result.setExamItemName(itemName);
        result.setExamItemCode(itemCode);
        result.setResult(resultValue);
        result.setIsAbnormal(isAbnormal);
        result.setAbnormalFlag(isAbnormal ? "abnormal" : null);
        result.setDescription(comment);
        return result;
    }

    /**
     * 生成体检编号
     */
    private String generateExamNo() {
        return "EX" + System.currentTimeMillis() + getRandomInt(1000, 9999);
    }

    /**
     * 获取随机值
     */
    private double getRandomValue(double min, double max) {
        return min + Math.random() * (max - min);
    }

    /**
     * 获取随机整数
     */
    private int getRandomInt(int min, int max) {
        return min + (int) (Math.random() * (max - min + 1));
    }

    /**
     * 计算年龄
     */
    private int calculateAge(LocalDate birthDate, LocalDate examDate) {
        return examDate.getYear() - birthDate.getYear();
    }

    /**
     * 计算健康评分（简单算法）
     */
    private int calculateHealthScore(int age) {
        int baseScore = 85;
        if (age > 60) baseScore -= 10;
        if (age > 70) baseScore -= 10;
        return baseScore + getRandomInt(-10, 10);
    }

    /**
     * 生成健康评估
     */
    private String generateHealthAssessment(int age) {
        List<String> assessments = new ArrayList<>();

        if (age < 30) {
            assessments.add("您的身体状况良好，建议保持健康生活方式");
        } else if (age < 50) {
            assessments.add("您的身体状况总体良好，注意定期体检");
        } else if (age < 65) {
            assessments.add("建议关注血压、血糖、血脂等指标");
            assessments.add("适当增加运动，保持健康饮食");
        } else {
            assessments.add("建议定期监测各项指标");
            assessments.add("保持适量运动，注意预防跌倒");
        }

        assessments.add("如有异常，请及时就医");

        return String.join("；", assessments);
    }

    /**
     * 获取体检数据统计信息
     */
    public ExamStatistics getStatistics() {
        ExamStatistics stats = new ExamStatistics();

        // 总体检数
        stats.setTotalExams(Math.toIntExact(healthExamRepository.count()));

        // 总检验结果数
        stats.setTotalLabResults(Math.toIntExact(labResultRepository.count()));

        // 总检查结果数
        stats.setTotalExamResults(Math.toIntExact(examResultRepository.count()));

        // 近30天体检数
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        stats.setRecentExams(Math.toIntExact(healthExamRepository.countByExamDateAfter(thirtyDaysAgo)));

        return stats;
    }

    /**
     * 生成历史体检数据
     *
     * @param patientId 患者ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param intervalMonths 间隔月数
     * @return 生成结果
     */
    @Transactional
    public HistoricalGenerationResult generateHistoricalData(Long patientId, LocalDate startDate, LocalDate endDate, int intervalMonths) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("患者不存在"));

        List<String> examNos = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            try {
                HealthExam exam = createHealthExam(patient, currentDate);
                exam = healthExamRepository.save(exam);

                // 生成检验结果
                generateLabResults(exam, patient);

                // 生成检查结果
                generateExamResults(exam, patient);

                examNos.add(exam.getExamNo());
                log.info("为患者 {} 生成历史体检数据，日期: {}", patient.getName(), currentDate);
            } catch (Exception e) {
                log.error("生成历史数据失败，日期: {}", currentDate, e);
            }

            currentDate = currentDate.plusMonths(intervalMonths);
            // 防止无限循环，最多生成10条历史数据
            if (examNos.size() >= 10) {
                break;
            }
        }

        return HistoricalGenerationResult.builder()
                .patientId(patientId)
                .startDate(startDate)
                .endDate(endDate)
                .generatedCount(examNos.size())
                .examNos(examNos)
                .message(String.format("成功生成 %d 条历史体检记录", examNos.size()))
                .build();
    }

    /**
     * 从体检记录计算年龄
     */
    private int calculateAgeFromExam(HealthExam exam) {
        Patient patient = patientRepository.findById(exam.getPatientId()).orElse(null);
        if (patient != null && patient.getBirthDate() != null) {
            return calculateAge(patient.getBirthDate(), exam.getExamDate());
        }
        return 50; // 默认年龄
    }

    /**
     * 生成指定疾病类型的异常检验结果
     */
    @Transactional
    public void generateAbnormalResultsForCondition(Long examId, String condition) {
        HealthExam exam = healthExamRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("体检记录不存在"));

        List<HealthExamLabResult> results = new ArrayList<>();

        switch (condition.toLowerCase()) {
            case "高血压":
                results.add(createLabResult(exam, "血压", "收缩压", "SBP",
                    getRandomValue(140, 180), "mmHg", 90, 140, 1));
                results.add(createLabResult(exam, "血压", "舒张压", "DBP",
                    getRandomValue(90, 110), "mmHg", 60, 90, 2));
                break;
            case "糖尿病":
                results.add(createLabResult(exam, "血糖", "空腹血糖", "GLU",
                    getRandomValue(7.0, 12.0), "mmol/L", 3.9, 6.1, 1));
                results.add(createLabResult(exam, "血糖", "糖化血红蛋白", "HbA1c",
                    getRandomValue(6.5, 9.0), "%", 4.0, 6.0, 2));
                break;
            case "高血脂":
                results.add(createLabResult(exam, "血脂", "总胆固醇", "TC",
                    getRandomValue(6.0, 8.0), "mmol/L", 2.8, 5.17, 1));
                results.add(createLabResult(exam, "血脂", "甘油三酯", "TG",
                    getRandomValue(2.0, 4.0), "mmol/L", 0.56, 1.7, 2));
                results.add(createLabResult(exam, "血脂", "低密度脂蛋白", "LDL-C",
                    getRandomValue(4.0, 5.0), "mmol/L", 0, 3.37, 3));
                break;
            case "肝功能异常":
                results.add(createLabResult(exam, "肝功能", "丙氨酸转氨酶", "ALT",
                    getRandomValue(80, 200), "U/L", 0, 40, 1));
                results.add(createLabResult(exam, "肝功能", "天门冬氨酸转氨酶", "AST",
                    getRandomValue(60, 150), "U/L", 0, 37, 2));
                break;
            case "肾功能异常":
                results.add(createLabResult(exam, "肾功能", "肌酐", "Cr",
                    getRandomValue(130, 200), "μmol/L", 57, 111, 1));
                results.add(createLabResult(exam, "肾功能", "尿素氮", "BUN",
                    getRandomValue(9.0, 15.0), "mmol/L", 2.9, 8.2, 2));
                break;
            default:
                log.warn("未知的疾病类型: {}", condition);
                return;
        }

        labResultRepository.saveAll(results);
        log.info("为体检 {} 生成 {} 相关的异常检验结果: {} 条", exam.getExamNo(), condition, results.size());
    }
}

