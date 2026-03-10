package com.health.datacenter.data.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 检验项目参考范围配置类
 * 提供常见检验项目的参考范围配置，支持不同年龄性别的差异化参考
 * 包括：血常规、生化、凝血、尿常规等常见检验项目
 */
@Component
public class LabItemReferenceConfig {

    /**
     * 参考范围配置存储
     */
    private final Map<String, List<ReferenceRange>> referenceRangeMap = new ConcurrentHashMap<>();

    /**
     * 项目临床意义配置
     */
    private final Map<String, ClinicalInfo> clinicalInfoMap = new ConcurrentHashMap<>();

    /**
     * 健康建议规则配置
     */
    private final Map<String, List<AdviceRule>> adviceRuleMap = new ConcurrentHashMap<>();

    /**
     * 危急值范围配置
     */
    private final Map<String, CriticalRange> criticalRangeMap = new ConcurrentHashMap<>();

    public LabItemReferenceConfig() {
        initializeBloodRoutineRanges();
        initializeBiochemistryRanges();
        initializeCoagulationRanges();
        initializeUrineRoutineRanges();
        initializeLipidRanges();
        initializeLiverFunctionRanges();
        initializeKidneyFunctionRanges();
        initializeThyroidRanges();
        initializeClinicalInfo();
        initializeAdviceRules();
        initializeCriticalRanges();
    }

    // ==================== 血常规 ====================

    private void initializeBloodRoutineRanges() {
        // 白细胞计数 (WBC)
        addReferenceRange("WBC", "白细胞计数", "10^9/L",
                ReferenceRange.of("ALL", null, null, "3.5", "9.5"));
        // 成人男性参考范围略有不同
        addReferenceRange("WBC", "白细胞计数", "10^9/L",
                ReferenceRange.of("ADULT", 18, 60, "3.5", "9.5"));
        // 儿童参考范围较高
        addReferenceRange("WBC", "白细胞计数", "10^9/L",
                ReferenceRange.of("CHILD", 0, 17, "5.0", "12.0"));

        // 红细胞计数 (RBC)
        addReferenceRange("RBC", "红细胞计数", "10^12/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "4.3", "5.8"));
        addReferenceRange("RBC", "红细胞计数", "10^12/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "3.8", "5.1"));
        addReferenceRange("RBC", "红细胞计数", "10^12/L",
                ReferenceRange.of("CHILD", 0, 17, "4.0", "5.2"));

        // 血红蛋白 (HGB/Hb)
        addReferenceRange("HGB", "血红蛋白", "g/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "130", "175"));
        addReferenceRange("HGB", "血红蛋白", "g/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "115", "150"));
        addReferenceRange("HGB", "血红蛋白", "g/L",
                ReferenceRange.of("CHILD", 6, 17, "110", "160"));

        // 血细胞比容 (HCT)
        addReferenceRange("HCT", "血细胞比容", "%",
                ReferenceRange.of("ADULT_MALE", 18, 60, "40", "50"));
        addReferenceRange("HCT", "血细胞比容", "%",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "37", "48"));

        // 血小板计数 (PLT)
        addReferenceRange("PLT", "血小板计数", "10^9/L",
                ReferenceRange.of("ALL", null, null, "125", "350"));

        // 平均红细胞体积 (MCV)
        addReferenceRange("MCV", "平均红细胞体积", "fL",
                ReferenceRange.of("ALL", null, null, "80", "100"));

        // 平均红细胞血红蛋白含量 (MCH)
        addReferenceRange("MCH", "平均红细胞血红蛋白含量", "pg",
                ReferenceRange.of("ALL", null, null, "27", "34"));

        // 平均红细胞血红蛋白浓度 (MCHC)
        addReferenceRange("MCHC", "平均红细胞血红蛋白浓度", "g/L",
                ReferenceRange.of("ALL", null, null, "320", "360"));

        // 中性粒细胞百分比 (NEUT%)
        addReferenceRange("NEUT_PCT", "中性粒细胞百分比", "%",
                ReferenceRange.of("ALL", null, null, "40", "75"));

        // 淋巴细胞百分比 (LYMPH%)
        addReferenceRange("LYMPH_PCT", "淋巴细胞百分比", "%",
                ReferenceRange.of("ALL", null, null, "20", "50"));

        // 单核细胞百分比 (MONO%)
        addReferenceRange("MONO_PCT", "单核细胞百分比", "%",
                ReferenceRange.of("ALL", null, null, "3", "10"));

        // 嗜酸性粒细胞百分比 (EO%)
        addReferenceRange("EO_PCT", "嗜酸性粒细胞百分比", "%",
                ReferenceRange.of("ALL", null, null, "0.5", "5"));
    }

    // ==================== 生化检验 ====================

    private void initializeBiochemistryRanges() {
        // 空腹血糖 (FPG/GLU)
        addReferenceRange("GLU", "葡萄糖", "mmol/L",
                ReferenceRange.of("ALL", null, null, "3.9", "6.1"));

        // 糖化血红蛋白 (HbA1c)
        addReferenceRange("HBA1C", "糖化血红蛋白", "%",
                ReferenceRange.of("ALL", null, null, "4.0", "6.0"));

        // 尿酸 (UA)
        addReferenceRange("UA", "尿酸", "umol/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "208", "428"));
        addReferenceRange("UA", "尿酸", "umol/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "155", "357"));

        // 肌酐 (Cr/CRE)
        addReferenceRange("CRE", "肌酐", "umol/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "57", "111"));
        addReferenceRange("CRE", "肌酐", "umol/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "41", "73"));

        // 尿素氮 (BUN)
        addReferenceRange("BUN", "尿素氮", "mmol/L",
                ReferenceRange.of("ALL", null, null, "2.9", "8.2"));

        // 钠 (Na)
        addReferenceRange("NA", "钠", "mmol/L",
                ReferenceRange.of("ALL", null, null, "137", "147"));

        // 钾 (K)
        addReferenceRange("K", "钾", "mmol/L",
                ReferenceRange.of("ALL", null, null, "3.5", "5.5"));

        // 氯 (Cl)
        addReferenceRange("CL", "氯", "mmol/L",
                ReferenceRange.of("ALL", null, null, "99", "110"));

        // 钙 (Ca)
        addReferenceRange("CA", "钙", "mmol/L",
                ReferenceRange.of("ALL", null, null, "2.25", "2.75"));

        // 磷 (P)
        addReferenceRange("P", "磷", "mmol/L",
                ReferenceRange.of("ADULT", 18, 60, "0.85", "1.51"));

        // 镁 (Mg)
        addReferenceRange("MG", "镁", "mmol/L",
                ReferenceRange.of("ALL", null, null, "0.7", "1.1"));
    }

    // ==================== 肝功能 ====================

    private void initializeLiverFunctionRanges() {
        // 丙氨酸转氨酶 (ALT/GPT)
        addReferenceRange("ALT", "丙氨酸转氨酶", "U/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "9", "50"));
        addReferenceRange("ALT", "丙氨酸转氨酶", "U/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "7", "35"));

        // 天门冬氨酸转氨酶 (AST/GOT)
        addReferenceRange("AST", "天门冬氨酸转氨酶", "U/L",
                ReferenceRange.of("ADULT", 18, 60, "15", "40"));

        // 谷氨酰转肽酶 (GGT)
        addReferenceRange("GGT", "谷氨酰转肽酶", "U/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "10", "60"));
        addReferenceRange("GGT", "谷氨酰转肽酶", "U/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "7", "45"));

        // 碱性磷酸酶 (ALP)
        addReferenceRange("ALP", "碱性磷酸酶", "U/L",
                ReferenceRange.of("ADULT", 18, 60, "45", "125"));

        // 总胆红素 (TBIL)
        addReferenceRange("TBIL", "总胆红素", "umol/L",
                ReferenceRange.of("ALL", null, null, "3.4", "20.5"));

        // 直接胆红素 (DBIL)
        addReferenceRange("DBIL", "直接胆红素", "umol/L",
                ReferenceRange.of("ALL", null, null, "0", "6.8"));

        // 间接胆红素 (IBIL)
        addReferenceRange("IBIL", "间接胆红素", "umol/L",
                ReferenceRange.of("ALL", null, null, "0", "13.7"));

        // 白蛋白 (ALB)
        addReferenceRange("ALB", "白蛋白", "g/L",
                ReferenceRange.of("ALL", null, null, "40", "55"));

        // 球蛋白 (GLB)
        addReferenceRange("GLB", "球蛋白", "g/L",
                ReferenceRange.of("ALL", null, null, "20", "40"));

        // 白球比 (A/G)
        addReferenceRange("AG_RATIO", "白球比", "",
                ReferenceRange.of("ALL", null, null, "1.2", "2.5"));
    }

    // ==================== 肾功能 ====================

    private void initializeKidneyFunctionRanges() {
        // 尿微量白蛋白 (mALB)
        addReferenceRange("MALB", "尿微量白蛋白", "mg/L",
                ReferenceRange.of("ALL", null, null, "0", "30"));

        // 尿微量白蛋白/肌酐比值 (UACR)
        addReferenceRange("UACR", "尿微量白蛋白/肌酐比值", "mg/g",
                ReferenceRange.of("ALL", null, null, "0", "30"));

        // 胱抑素C (CysC)
        addReferenceRange("CYSC", "胱抑素C", "mg/L",
                ReferenceRange.of("ALL", null, null, "0.51", "1.09"));

        // beta2微球蛋白 (beta2-MG)
        addReferenceRange("BETA2_MG", "β2微球蛋白", "mg/L",
                ReferenceRange.of("ALL", null, null, "0.8", "2.0"));
    }

    // ==================== 血脂 ====================

    private void initializeLipidRanges() {
        // 总胆固醇 (TC)
        addReferenceRange("TC", "总胆固醇", "mmol/L",
                ReferenceRange.of("ALL", null, null, "2.8", "5.17"));

        // 甘油三酯 (TG)
        addReferenceRange("TG", "甘油三酯", "mmol/L",
                ReferenceRange.of("ALL", null, null, "0.56", "1.7"));

        // 高密度脂蛋白胆固醇 (HDL-C)
        addReferenceRange("HDL_C", "高密度脂蛋白胆固醇", "mmol/L",
                ReferenceRange.of("ADULT_MALE", 18, 60, "1.16", "1.42"));
        addReferenceRange("HDL_C", "高密度脂蛋白胆固醇", "mmol/L",
                ReferenceRange.of("ADULT_FEMALE", 18, 60, "1.29", "1.55"));

        // 低密度脂蛋白胆固醇 (LDL-C)
        addReferenceRange("LDL_C", "低密度脂蛋白胆固醇", "mmol/L",
                ReferenceRange.of("ALL", null, null, "0", "3.37"));

        // 载脂蛋白A1 (ApoA1)
        addReferenceRange("APOA1", "载脂蛋白A1", "g/L",
                ReferenceRange.of("ALL", null, null, "1.2", "1.6"));

        // 载脂蛋白B (ApoB)
        addReferenceRange("APOB", "载脂蛋白B", "g/L",
                ReferenceRange.of("ALL", null, null, "0.8", "1.1"));

        // 脂蛋白a (Lp(a))
        addReferenceRange("LP_A", "脂蛋白a", "mg/L",
                ReferenceRange.of("ALL", null, null, "0", "300"));
    }

    // ==================== 凝血功能 ====================

    private void initializeCoagulationRanges() {
        // 凝血酶原时间 (PT)
        addReferenceRange("PT", "凝血酶原时间", "s",
                ReferenceRange.of("ALL", null, null, "11.0", "14.5"));

        // 活化部分凝血活酶时间 (APTT)
        addReferenceRange("APTT", "活化部分凝血活酶时间", "s",
                ReferenceRange.of("ALL", null, null, "28.0", "42.0"));

        // 凝血酶时间 (TT)
        addReferenceRange("TT", "凝血酶时间", "s",
                ReferenceRange.of("ALL", null, null, "14.0", "21.0"));

        // 纤维蛋白原 (FIB)
        addReferenceRange("FIB", "纤维蛋白原", "g/L",
                ReferenceRange.of("ALL", null, null, "2.0", "4.0"));

        // 国际标准化比值 (INR)
        addReferenceRange("INR", "国际标准化比值", "",
                ReferenceRange.of("ALL", null, null, "0.8", "1.2"));

        // D-二聚体 (D-Dimer)
        addReferenceRange("D_DIMER", "D-二聚体", "mg/L",
                ReferenceRange.of("ALL", null, null, "0", "0.5"));
    }

    // ==================== 尿常规 ====================

    private void initializeUrineRoutineRanges() {
        // 尿比重 (SG)
        addReferenceRange("SG", "尿比重", "",
                ReferenceRange.of("ALL", null, null, "1.003", "1.030"));

        // 尿pH值
        addReferenceRange("PH", "尿pH值", "",
                ReferenceRange.of("ALL", null, null, "4.6", "8.0"));

        // 尿蛋白 (PRO) - 定性
        // 阴性或微量

        // 尿白细胞 (LEU) - 定性
        // 阴性

        // 尿红细胞 (BLD) - 定性
        // 阴性

        // 尿糖 (GLU) - 定性
        // 阴性

        // 尿酮体 (KET) - 定性
        // 阴性

        // 尿胆原 (URO) - 定性
        addReferenceRange("URO", "尿胆原", "umol/L",
                ReferenceRange.of("ALL", null, null, "0.2", "3.2"));

        // 尿胆红素 (BIL) - 定性
        // 阴性

        // 尿亚硝酸盐 (NIT) - 定性
        // 阴性
    }

    // ==================== 甲状腺功能 ====================

    private void initializeThyroidRanges() {
        // 促甲状腺激素 (TSH)
        addReferenceRange("TSH", "促甲状腺激素", "mIU/L",
                ReferenceRange.of("ADULT", 18, 60, "0.3", "5.0"));

        // 游离甲状腺素 (FT4)
        addReferenceRange("FT4", "游离甲状腺素", "pmol/L",
                ReferenceRange.of("ALL", null, null, "12.0", "22.0"));

        // 游离三碘甲状腺原氨酸 (FT3)
        addReferenceRange("FT3", "游离三碘甲状腺原氨酸", "pmol/L",
                ReferenceRange.of("ALL", null, null, "3.1", "6.8"));

        // 总甲状腺素 (TT4)
        addReferenceRange("TT4", "总甲状腺素", "nmol/L",
                ReferenceRange.of("ADULT", 18, 60, "65", "155"));

        // 总三碘甲状腺原氨酸 (TT3)
        addReferenceRange("TT3", "总三碘甲状腺原氨酸", "nmol/L",
                ReferenceRange.of("ADULT", 18, 60, "1.3", "3.1"));

        // 甲状腺过氧化物酶抗体 (TPOAb)
        addReferenceRange("TPO_AB", "甲状腺过氧化物酶抗体", "IU/mL",
                ReferenceRange.of("ALL", null, null, "0", "34"));

        // 甲状腺球蛋白抗体 (TGAb)
        addReferenceRange("TG_AB", "甲状腺球蛋白抗体", "IU/mL",
                ReferenceRange.of("ALL", null, null, "0", "115"));
    }

    // ==================== 临床意义配置 ====================

    private void initializeClinicalInfo() {
        // 白细胞
        clinicalInfoMap.put("WBC", new ClinicalInfo(
                "白细胞是人体的免疫卫士，参与免疫防御功能",
                List.of("增高：可能见于细菌感染、炎症、白血病、应激状态等",
                        "降低：可能见于病毒感染、再生障碍性贫血、免疫系统疾病、放化疗后等"),
                List.of("血液科", "感染科", "风湿免疫科")
        ));

        // 血红蛋白
        clinicalInfoMap.put("HGB", new ClinicalInfo(
                "血红蛋白是红细胞内的主要蛋白质，负责运输氧气",
                List.of("增高：可能见于真性红细胞增多症、慢性缺氧、脱水等",
                        "降低：提示贫血，可能见于缺铁、出血、溶血、骨髓造血功能异常等"),
                List.of("血液科", "消化内科", "妇科")
        ));

        // 血小板
        clinicalInfoMap.put("PLT", new ClinicalInfo(
                "血小板参与止血和血栓形成",
                List.of("增高：可能见于原发性血小板增多症、炎症感染、缺铁性贫血等",
                        "降低：可能见于ITP、再生障碍性贫血、白血病、化疗后等，有出血风险"),
                List.of("血液科", "风湿免疫科")
        ));

        // 空腹血糖
        clinicalInfoMap.put("GLU", new ClinicalInfo(
                "血糖是人体最重要的能量来源，空腹血糖反映基础胰岛素分泌功能",
                List.of("偏高：可能提示糖尿病前期或糖尿病，建议进一步做糖耐量试验",
                        "偏低：可能见于低血糖症、胰岛素瘤、严重营养不良等"),
                List.of("内分泌科", "营养科")
        ));

        // 糖化血红蛋白
        clinicalInfoMap.put("HBA1C", new ClinicalInfo(
                "糖化血红蛋白反映近2-3个月的平均血糖水平，是糖尿病控制的重要指标",
                List.of("≥6.5%：可诊断糖尿病",
                        "5.7%-6.4%：糖尿病前期",
                        "＜5.7%：正常"),
                List.of("内分泌科")
        ));

        // 丙氨酸转氨酶
        clinicalInfoMap.put("ALT", new ClinicalInfo(
                "ALT主要存在于肝细胞中，是肝损伤的敏感指标",
                List.of("偏高：可能见于肝炎、脂肪肝、药物性肝损伤、酒精性肝病等",
                        "显著升高（＞正常上限10倍）：提示急性肝损伤"),
                List.of("消化内科", "肝病科", "感染科")
        ));

        // 天门冬氨酸转氨酶
        clinicalInfoMap.put("AST", new ClinicalInfo(
                "AST存在于肝细胞、心肌、骨骼肌中",
                List.of("偏高：可能见于肝病、心肌梗死、肌炎等",
                        "AST/ALT比值＞1：可能提示酒精性肝病或肝硬化"),
                List.of("消化内科", "心血管内科", "肝病科")
        ));

        // 总胆固醇
        clinicalInfoMap.put("TC", new ClinicalInfo(
                "胆固醇是细胞膜的重要成分，但过高增加心血管疾病风险",
                List.of("边缘升高：5.17-6.19 mmol/L",
                        "升高：≥6.22 mmol/L，增加动脉粥样硬化风险"),
                List.of("心血管内科", "内分泌科", "营养科")
        ));

        // 甘油三酯
        clinicalInfoMap.put("TG", new ClinicalInfo(
                "甘油三酯是人体内储存能量的形式，过高与心血管病和胰腺炎风险相关",
                List.of("边缘升高：1.7-2.25 mmol/L",
                        "升高：≥2.26 mmol/L",
                        "显著升高（＞5.6 mmol/L）：有急性胰腺炎风险"),
                List.of("心血管内科", "内分泌科", "消化内科", "营养科")
        ));

        // 尿酸
        clinicalInfoMap.put("UA", new ClinicalInfo(
                "尿酸是嘌呤代谢的终产物，过高可导致痛风和肾结石",
                List.of("偏高：提示高尿酸血症，可能发展为痛风，需要控制饮食",
                        "显著升高：需要药物治疗，预防痛风发作和肾损害"),
                List.of("内分泌科", "肾内科", "风湿免疫科", "营养科")
        ));

        // 肌酐
        clinicalInfoMap.put("CRE", new ClinicalInfo(
                "肌酐是肌肉代谢产物，主要通过肾脏排泄，是评估肾功能的重要指标",
                List.of("偏高：提示肾功能受损，可能见于肾炎、糖尿病肾病、高血压肾病等",
                        "需要结合eGFR综合评估肾功能分期"),
                List.of("肾内科", "内分泌科", "心血管内科")
        ));

        // TSH
        clinicalInfoMap.put("TSH", new ClinicalInfo(
                "TSH是调节甲状腺功能的主要激素，是甲状腺功能异常最敏感的指标",
                List.of("偏高：提示甲状腺功能减退（甲减）",
                        "降低：提示甲状腺功能亢进（甲亢）"),
                List.of("内分泌科")
        ));

        // 凝血酶原时间
        clinicalInfoMap.put("PT", new ClinicalInfo(
                "PT反映外源性凝血途径功能",
                List.of("延长：可能见于凝血因子缺乏、肝病、使用抗凝药物等",
                        "缩短：可能见于高凝状态、血栓风险"),
                List.of("血液科", "心血管内科")
        ));
    }

    // ==================== 健康建议规则配置 ====================

    private void initializeAdviceRules() {
        // 高血糖建议
        adviceRuleMap.put("GLU_HIGH", List.of(
                new AdviceRule("DIET", "控制碳水化合物摄入", "减少精米白面，增加全谷物和蔬菜，避免含糖饮料", "HIGH"),
                new AdviceRule("EXERCISE", "规律运动", "每周至少150分钟中等强度有氧运动，如快走、游泳", "HIGH"),
                new AdviceRule("LIFESTYLE", "控制体重", "将BMI维持在18.5-24之间，特别是减少腰腹部脂肪", "MEDIUM"),
                new AdviceRule("MEDICAL", "就医检查", "建议进行糖耐量试验和糖化血红蛋白检测", "HIGH")
        ));

        // 高血压建议（基于血压检验结果）
        adviceRuleMap.put("BP_HIGH", List.of(
                new AdviceRule("DIET", "低盐饮食", "每日食盐摄入不超过6克，避免腌制食品", "HIGH"),
                new AdviceRule("LIFESTYLE", "戒烟限酒", "完全戒烟，限制酒精摄入", "HIGH"),
                new AdviceRule("EXERCISE", "规律运动", "每周4-7天中等强度有氧运动", "HIGH"),
                new AdviceRule("MEDICAL", "规范用药", "如已确诊，需按时服药，不可自行停药", "HIGH")
        ));

        // 高血脂建议
        adviceRuleMap.put("LIPID_HIGH", List.of(
                new AdviceRule("DIET", "低脂饮食", "减少动物脂肪摄入，增加鱼类和植物蛋白", "HIGH"),
                new AdviceRule("DIET", "增加膳食纤维", "多吃蔬菜、水果、全谷物", "MEDIUM"),
                new AdviceRule("EXERCISE", "规律运动", "每周至少150分钟中等强度有氧运动", "HIGH"),
                new AdviceRule("LIFESTYLE", "控制体重", "减重有助于改善血脂异常", "MEDIUM"),
                new AdviceRule("RECHECK", "定期复查", "每3-6个月复查血脂四项", "MEDIUM")
        ));

        // 高尿酸建议
        adviceRuleMap.put("UA_HIGH", List.of(
                new AdviceRule("DIET", "低嘌呤饮食", "避免动物内脏、海鲜、肉汤，限制红肉摄入", "HIGH"),
                new AdviceRule("LIFESTYLE", "戒酒", "特别是啤酒和白酒，红酒也要限制", "HIGH"),
                new AdviceRule("LIFESTYLE", "多饮水", "每日饮水2000ml以上，促进尿酸排泄", "HIGH"),
                new AdviceRule("SPECIALIST", "专科就诊", "建议风湿免疫科或内分泌科就诊", "MEDIUM")
        ));

        // 肝功能异常建议
        adviceRuleMap.put("LIVER_HIGH", List.of(
                new AdviceRule("LIFESTYLE", "戒酒", "酒精是肝脏的重要致病因素，必须戒酒", "HIGH"),
                new AdviceRule("DIET", "均衡饮食", "减少高脂肪食物，增加蛋白质和维生素摄入", "MEDIUM"),
                new AdviceRule("LIFESTYLE", "控制体重", "超重和肥胖是脂肪肝的重要危险因素", "MEDIUM"),
                new AdviceRule("MEDICAL", "查明病因", "建议做肝脏B超和肝炎病毒检查", "HIGH"),
                new AdviceRule("SPECIALIST", "肝病科就诊", "建议消化内科或肝病科进一步检查", "HIGH")
        ));

        // 贫血建议
        adviceRuleMap.put("ANEMIA", List.of(
                new AdviceRule("DIET", "补铁饮食", "增加红肉、动物肝脏、血制品等富铁食物", "HIGH"),
                new AdviceRule("DIET", "补充维生素C", "维生素C可促进铁吸收", "MEDIUM"),
                new AdviceRule("MEDICAL", "查明病因", "需要进一步检查贫血原因（缺铁、溶血、失血等）", "HIGH"),
                new AdviceRule("SPECIALIST", "血液科就诊", "建议血液科进一步检查和治疗", "MEDIUM")
        ));

        // 肾功能异常建议
        adviceRuleMap.put("KIDNEY_HIGH", List.of(
                new AdviceRule("MEDICAL", "规范治疗", "需要肾内科规范治疗，控制病情进展", "HIGH"),
                new AdviceRule("DIET", "优质低蛋白饮食", "限制植物蛋白，增加优质动物蛋白", "HIGH"),
                new AdviceRule("LIFESTYLE", "控制血压血糖", "血压和血糖控制可延缓肾病进展", "HIGH"),
                new AdviceRule("SPECIALIST", "肾内科就诊", "立即肾内科就诊，评估肾功能分期", "HIGH")
        ));

        // 甲状腺异常建议
        adviceRuleMap.put("THYROID_ABNORMAL", List.of(
                new AdviceRule("LIFESTYLE", "规律作息", "保证充足睡眠，避免过度劳累", "MEDIUM"),
                new AdviceRule("DIET", "合理饮食", "甲亢需高蛋白高热量饮食，甲减需控制总热量", "MEDIUM"),
                new AdviceRule("MEDICAL", "规范治疗", "在医生指导下规范用药，定期复查", "HIGH"),
                new AdviceRule("SPECIALIST", "内分泌科就诊", "建议内分泌科专科诊治", "HIGH")
        ));
    }

    // ==================== 危急值配置 ====================

    private void initializeCriticalRanges() {
        // 血糖危急值
        criticalRangeMap.put("GLU_LOW", new CriticalRange("GLU", "2.8", null, "严重低血糖，可能导致昏迷"));
        criticalRangeMap.put("GLU_HIGH", new CriticalRange("GLU", null, "33.3", "严重高血糖，可能诱发糖尿病酮症酸中毒"));

        // 血钾危急值
        criticalRangeMap.put("K_LOW", new CriticalRange("K", "2.8", null, "严重低钾血症，可能导致心律失常"));
        criticalRangeMap.put("K_HIGH", new CriticalRange("K", null, "6.5", "严重高钾血症，可能导致心脏骤停"));

        // 血钠危急值
        criticalRangeMap.put("NA_LOW", new CriticalRange("NA", "120", null, "严重低钠血症，可能导致脑水肿"));
        criticalRangeMap.put("NA_HIGH", new CriticalRange("NA", null, "160", "严重高钠血症，可能导致脱水"));

        // 血小板危急值
        criticalRangeMap.put("PLT_LOW", new CriticalRange("PLT", "20", null, "严重血小板减少，有自发性出血风险"));
        criticalRangeMap.put("PLT_HIGH", new CriticalRange("PLT", "1000", null, "严重血小板增多，有血栓风险"));

        // 白细胞危急值
        criticalRangeMap.put("WBC_LOW", new CriticalRange("WBC", "1.0", null, "严重粒细胞缺乏，感染风险极高"));
        criticalRangeMap.put("WBC_HIGH", new CriticalRange("WBC", null, "50", "白细胞显著增高，可能为白血病"));

        // 血红蛋白危急值
        criticalRangeMap.put("HGB_LOW", new CriticalRange("HGB", "60", null, "严重贫血，可能需要输血"));

        // 肌酐危急值
        criticalRangeMap.put("CRE_HIGH", new CriticalRange("CRE", "707", null, "尿毒症期，需要透析评估"));

        // ALT危急值
        criticalRangeMap.put("ALT_HIGH", new CriticalRange("ALT", null, "1000", "严重肝损伤，可能为急性肝衰竭"));

        // TSH危急值
        criticalRangeMap.put("TSH_LOW", new CriticalRange("TSH", "0.1", null, "严重甲状腺毒症"));
        criticalRangeMap.put("TSH_HIGH", new CriticalRange("TSH", null, "50", "严重甲状腺功能减退"));
    }

    // ==================== 公共方法 ====================

    /**
     * 添加参考范围
     */
    private void addReferenceRange(String itemCode, String itemName, String unit, ReferenceRange range) {
        referenceRangeMap.computeIfAbsent(itemCode, k -> new ArrayList<>()).add(range);
    }

    /**
     * 获取项目所有参考范围
     */
    public List<ReferenceRange> getReferenceRanges(String itemCode) {
        return referenceRangeMap.getOrDefault(itemCode.toUpperCase(), Collections.emptyList());
    }

    /**
     * 根据人群获取参考范围
     */
    public ReferenceRange getReferenceRange(String itemCode, Integer age, String gender) {
        List<ReferenceRange> ranges = getReferenceRanges(itemCode);
        if (ranges.isEmpty()) {
            return null;
        }

        // 优先匹配特定人群
        for (ReferenceRange range : ranges) {
            if (range.matches(age, gender)) {
                return range;
            }
        }

        // 返回通用范围
        return ranges.stream()
                .filter(r -> "ALL".equals(r.populationType))
                .findFirst()
                .orElse(null);
    }

    /**
     * 获取默认参考范围
     */
    public ReferenceRange getDefaultReferenceRange(String itemCode) {
        List<ReferenceRange> ranges = getReferenceRanges(itemCode);
        return ranges.stream()
                .filter(r -> "ALL".equals(r.getPopulationType()))
                .findFirst()
                .orElse(ranges.stream().findFirst().orElse(null));
    }

    /**
     * 获取临床意义信息
     */
    public ClinicalInfo getClinicalInfo(String itemCode) {
        return clinicalInfoMap.get(itemCode.toUpperCase());
    }

    /**
     * 获取健康建议规则
     */
    public List<AdviceRule> getAdviceRules(String conditionCode) {
        return adviceRuleMap.getOrDefault(conditionCode, Collections.emptyList());
    }

    /**
     * 检查是否为危急值
     */
    public boolean isCriticalValue(String itemCode, BigDecimal value) {
        String codeUpper = itemCode.toUpperCase();
        for (CriticalRange critical : criticalRangeMap.values()) {
            if (critical.getItemCode().equals(codeUpper)) {
                BigDecimal min = critical.getMin() != null ? new BigDecimal(critical.getMin()) : null;
                BigDecimal max = critical.getMax() != null ? new BigDecimal(critical.getMax()) : null;
                if (min != null && value.compareTo(min) < 0) {
                    return true;
                }
                if (max != null && value.compareTo(max) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取危急值说明
     */
    public String getCriticalDescription(String itemCode, BigDecimal value) {
        String codeUpper = itemCode.toUpperCase();
        for (CriticalRange critical : criticalRangeMap.values()) {
            if (critical.getItemCode().equals(codeUpper)) {
                BigDecimal min = critical.getMin() != null ? new BigDecimal(critical.getMin()) : null;
                BigDecimal max = critical.getMax() != null ? new BigDecimal(critical.getMax()) : null;
                if (min != null && value.compareTo(min) < 0) {
                    return critical.getDescription();
                }
                if (max != null && value.compareTo(max) > 0) {
                    return critical.getDescription();
                }
            }
        }
        return null;
    }

    // ==================== 内部类 ====================

    /**
     * 参考范围
     */
    @Data
    public static class ReferenceRange {
        private String populationType;
        private Integer ageMin;
        private Integer ageMax;
        private String gender;
        private BigDecimal min;
        private BigDecimal max;
        private String rangeText;

        public static ReferenceRange of(String populationType, Integer ageMin, Integer ageMax,
                                        String min, String max) {
            ReferenceRange range = new ReferenceRange();
            range.populationType = populationType;
            range.ageMin = ageMin;
            range.ageMax = ageMax;
            range.min = new BigDecimal(min);
            range.max = new BigDecimal(max);
            range.rangeText = min + "-" + max;
            return range;
        }

        public boolean matches(Integer age, String gender) {
            if ("ALL".equals(populationType)) {
                return true;
            }

            // 年龄匹配
            boolean ageMatch = true;
            if (ageMin != null && (age == null || age < ageMin)) {
                ageMatch = false;
            }
            if (ageMax != null && (age == null || age > ageMax)) {
                ageMatch = false;
            }

            // 性别匹配
            boolean genderMatch = true;
            if (gender != null) {
                if ("ADULT_MALE".equals(populationType) && !"M".equals(gender)) {
                    genderMatch = false;
                }
                if ("ADULT_FEMALE".equals(populationType) && !"F".equals(gender)) {
                    genderMatch = false;
                }
            }

            return ageMatch && genderMatch;
        }
    }

    /**
     * 临床意义信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClinicalInfo {
        private String description;
        private List<String> abnormalMeanings;
        private List<String> recommendedDepartments;
    }

    /**
     * 健康建议规则
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdviceRule {
        private String type;
        private String title;
        private String content;
        private String priority;
    }

    /**
     * 危急值范围
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CriticalRange {
        private String itemCode;
        private String min;
        private String max;
        private String description;
    }
}
