package com.health.intelligence.knowledge.service.impl;

import com.health.intelligence.knowledge.entity.*;
import com.health.intelligence.knowledge.repository.*;
import com.health.intelligence.knowledge.service.KnowledgeGraphService;
import com.health.intelligence.knowledge.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识图谱服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeGraphServiceImpl implements KnowledgeGraphService {

    private final PatientNodeRepository patientRepository;
    private final DiseaseNodeRepository diseaseRepository;
    private final MedicationNodeRepository medicationRepository;
    private final SymptomNodeRepository symptomRepository;
    private final ExaminationNodeRepository examinationRepository;
    private final IndicatorNodeRepository indicatorRepository;

    @Override
    public KnowledgeGraphVO getPatientKnowledgeGraph(Long patientId, Integer depth) {
        Optional<PatientNode> patientOpt = patientRepository.findByPatientId(patientId);
        if (patientOpt.isEmpty()) {
            return KnowledgeGraphVO.builder()
                    .nodes(new ArrayList<>())
                    .links(new ArrayList<>())
                    .build();
        }

        PatientNode patient = patientOpt.get();
        List<KnowledgeGraphVO.Node> nodes = new ArrayList<>();
        List<KnowledgeGraphVO.Link> links = new ArrayList<>();

        // 添加患者节点
        Map<String, Object> patientProps = new HashMap<>();
        patientProps.put("patientId", patient.getPatientId());
        patientProps.put("name", patient.getName());
        patientProps.put("age", patient.getAge());
        patientProps.put("gender", patient.getGender());

        nodes.add(KnowledgeGraphVO.Node.builder()
                .id("patient_" + patient.getId())
                .label(patient.getName())
                .type("Patient")
                .properties(patientProps)
                .size(30)
                .color("#5470c6")
                .build());

        // 添加疾病节点和关系
        int nodeIndex = nodes.size();
        for (DiseaseNode disease : patient.getDiseases()) {
            String nodeId = "disease_" + disease.getId();
            nodes.add(createDiseaseNode(disease, nodeId));
            links.add(KnowledgeGraphVO.Link.builder()
                    .source("patient_" + patient.getId())
                    .target(nodeId)
                    .label("HAS_DISEASE")
                    .build());
        }

        // 添加药物节点和关系
        for (MedicationNode medication : patient.getMedications()) {
            String nodeId = "medication_" + medication.getId();
            nodes.add(createMedicationNode(medication, nodeId));
            links.add(KnowledgeGraphVO.Link.builder()
                    .source("patient_" + patient.getId())
                    .target(nodeId)
                    .label("TAKES_MEDICATION")
                    .build());
        }

        // 添加症状节点和关系
        for (SymptomNode symptom : patient.getSymptoms()) {
            String nodeId = "symptom_" + symptom.getId();
            nodes.add(createSymptomNode(symptom, nodeId));
            links.add(KnowledgeGraphVO.Link.builder()
                    .source("patient_" + patient.getId())
                    .target(nodeId)
                    .label("HAS_SYMPTOM")
                    .build());
        }

        // 添加检查节点和关系
        for (ExaminationNode exam : patient.getExaminations()) {
            String nodeId = "exam_" + exam.getId();
            nodes.add(createExaminationNode(exam, nodeId));
            links.add(KnowledgeGraphVO.Link.builder()
                    .source("patient_" + patient.getId())
                    .target(nodeId)
                    .label("UNDERWENT_EXAMINATION")
                    .build());
        }

        // 统计信息
        Map<String, Integer> nodeTypeStats = new HashMap<>();
        nodeTypeStats.put("Patient", 1);
        nodeTypeStats.put("Disease", (int) patient.getDiseases().size());
        nodeTypeStats.put("Medication", (int) patient.getMedications().size());
        nodeTypeStats.put("Symptom", (int) patient.getSymptoms().size());
        nodeTypeStats.put("Examination", (int) patient.getExaminations().size());

        Map<String, Integer> linkTypeStats = new HashMap<>();
        for (KnowledgeGraphVO.Link link : links) {
            linkTypeStats.merge(link.getLabel(), 1, Integer::sum);
        }

        KnowledgeGraphVO.GraphStats stats = KnowledgeGraphVO.GraphStats.builder()
                .totalNodes(nodes.size())
                .totalLinks(links.size())
                .nodeTypeStats(nodeTypeStats)
                .linkTypeStats(linkTypeStats)
                .build();

        return KnowledgeGraphVO.builder()
                .nodes(nodes)
                .links(links)
                .stats(stats)
                .build();
    }

    @Override
    @Cacheable(value = "diseaseAnalysis", key = "#symptoms.hashCode()")
    public List<DiseaseAnalysisVO> analyzeDiseasesBySymptoms(List<String> symptoms) {
        log.info("Analyzing diseases for symptoms: {}", symptoms);

        // 根据症状匹配疾病
        List<?> possibleDiseases = diseaseRepository.findPossibleDiseasesBySymptoms(symptoms);

        return possibleDiseases.stream()
                .map(result -> {
                    // 这里需要根据实际的查询结果结构来映射
                    DiseaseAnalysisVO analysis = DiseaseAnalysisVO.builder()
                            .matchedSymptoms(1)
                            .probability(0.5)
                            .commonSymptoms(new ArrayList<>())
                            .recommendedExaminations(new ArrayList<>())
                            .recommendedMedications(new ArrayList<>())
                            .relatedDiseases(new ArrayList<>())
                            .prevention("请咨询专业医生获取详细建议")
                            .medicalAdvice("建议及时就医，进行全面检查")
                            .build();
                    return analysis;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicationInteractionVO> checkMedicationInteractions(List<String> medications) {
        log.info("Checking medication interactions for: {}", medications);

        List<MedicationInteractionVO> interactions = new ArrayList<>();

        // 检查每对药物之间的相互作用
        for (int i = 0; i < medications.size(); i++) {
            for (int j = i + 1; j < medications.size(); j++) {
                String med1 = medications.get(i);
                String med2 = medications.get(j);

                List<MedicationNode> medInteractionNodes = medicationRepository.findInteractions(med1);
                boolean hasInteraction = medInteractionNodes.stream()
                        .anyMatch(m -> m.getGenericName().contains(med2) || med2.contains(m.getGenericName()));

                if (hasInteraction) {
                    interactions.add(MedicationInteractionVO.builder()
                            .medication1(med1)
                            .medication2(med2)
                            .interactionType("需要关注")
                            .description("这两种药物可能存在相互作用")
                            .riskLevel(2)
                            .recommendation("建议在医生指导下使用，注意观察不良反应")
                            .shouldAvoid(false)
                            .build());
                }
            }
        }

        return interactions;
    }

    @Override
    public PatientKnowledgeVO getPatientKnowledgeOverview(Long patientId) {
        Optional<PatientNode> patientOpt = patientRepository.findByPatientId(patientId);
        if (patientOpt.isEmpty()) {
            return null;
        }

        PatientNode patient = patientOpt.get();

        // 转换疾病信息
        List<PatientKnowledgeVO.DiseaseInfo> diseases = patient.getDiseases().stream()
                .map(d -> PatientKnowledgeVO.DiseaseInfo.builder()
                        .name(d.getName())
                        .severity(d.getSeverity())
                        .isChronic(d.getIsChronic())
                        .diagnosedDate(null)
                        .build())
                .collect(Collectors.toList());

        // 转换药物信息
        List<PatientKnowledgeVO.MedicationInfo> medications = patient.getMedications().stream()
                .map(m -> PatientKnowledgeVO.MedicationInfo.builder()
                        .name(m.getGenericName())
                        .dosage(m.getDosage())
                        .frequency(null)
                        .startDate(null)
                        .build())
                .collect(Collectors.toList());

        // 转换症状信息
        List<PatientKnowledgeVO.SymptomInfo> symptoms = patient.getSymptoms().stream()
                .map(s -> PatientKnowledgeVO.SymptomInfo.builder()
                        .name(s.getName())
                        .severity(s.getSeverity())
                        .duration(s.getDurationType())
                        .reportedDate(null)
                        .build())
                .collect(Collectors.toList());

        // 风险评估
        PatientKnowledgeVO.HealthRiskAssessment riskAssessment = assessHealthRisk(patient);

        // 健康建议
        List<String> recommendations = generateRecommendations(patient);

        return PatientKnowledgeVO.builder()
                .patientId(patient.getPatientId())
                .patientName(patient.getName())
                .diseases(diseases)
                .medications(medications)
                .symptoms(symptoms)
                .examinations(new ArrayList<>())
                .riskAssessment(riskAssessment)
                .recommendations(recommendations)
                .build();
    }

    @Override
    public List<?> searchDiseases(String keyword) {
        return diseaseRepository.findByNameContaining(keyword).stream()
                .map(d -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("code", d.getCode());
                    result.put("name", d.getName());
                    result.put("category", d.getCategory());
                    result.put("description", d.getDescription());
                    return result;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<?> searchMedications(String keyword) {
        return medicationRepository.searchMedications(keyword).stream()
                .map(m -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("code", m.getCode());
                    result.put("genericName", m.getGenericName());
                    result.put("brandName", m.getBrandName());
                    result.put("category", m.getCategory());
                    return result;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<?> searchSymptoms(String keyword) {
        return symptomRepository.searchSymptoms(keyword).stream()
                .map(s -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("code", s.getCode());
                    result.put("name", s.getName());
                    result.put("category", s.getCategory());
                    result.put("bodyPart", s.getBodyPart());
                    return result;
                })
                .collect(Collectors.toList());
    }

    @Override
    public DiseaseDetailVO getDiseaseDetail(String diseaseName) {
        List<DiseaseNode> diseases = diseaseRepository.findByNameContaining(diseaseName);
        if (diseases.isEmpty()) {
            return null;
        }

        DiseaseNode disease = diseases.get(0);

        // 获取相关症状
        List<String> symptoms = disease.getSymptoms().stream()
                .map(SymptomNode::getName)
                .collect(Collectors.toList());

        // 获取推荐药物
        List<DiseaseDetailVO.MedicationRef> medications = disease.getMedications().stream()
                .map(m -> DiseaseDetailVO.MedicationRef.builder()
                        .name(m.getGenericName())
                        .indication(m.getIndications())
                        .usage(m.getDosage())
                        .build())
                .collect(Collectors.toList());

        // 获取推荐检查
        List<String> examinations = disease.getExaminations().stream()
                .map(ExaminationNode::getName)
                .collect(Collectors.toList());

        // 获取相关疾病
        List<DiseaseDetailVO.RelatedDisease> relatedDiseases = disease.getRelatedDiseases().stream()
                .map(rd -> DiseaseDetailVO.RelatedDisease.builder()
                        .name(rd.getName())
                        .relationType("相关")
                        .build())
                .collect(Collectors.toList());

        // 并发症
        List<String> complications = disease.getComplications() != null
                ? Arrays.asList(disease.getComplications().split(","))
                : new ArrayList<>();

        return DiseaseDetailVO.builder()
                .code(disease.getCode())
                .name(disease.getName())
                .category(disease.getCategory())
                .description(disease.getDescription())
                .severity(disease.getSeverity())
                .isChronic(disease.getIsChronic())
                .isInfectious(disease.getIsInfectious())
                .commonSymptoms(symptoms)
                .recommendedMedications(medications)
                .recommendedExaminations(examinations)
                .treatment(disease.getTreatment())
                .prevention(disease.getPrevention())
                .complications(complications)
                .relatedDiseases(relatedDiseases)
                .build();
    }

    @Override
    public MedicationDetailVO getMedicationDetail(String medicationName) {
        List<MedicationNode> medications = medicationRepository.findByGenericNameContaining(medicationName);
        if (medications.isEmpty()) {
            return null;
        }

        MedicationNode medication = medications.get(0);

        // 副作用列表
        List<String> sideEffects = medication.getSideEffects() != null
                ? Arrays.asList(medication.getSideEffects().split(","))
                : new ArrayList<>();

        // 治疗的疾病
        List<String> treatedDiseases = medication.getDiseases().stream()
                .map(DiseaseNode::getName)
                .collect(Collectors.toList());

        // 缓解的症状
        List<String> relievedSymptoms = medication.getSymptoms().stream()
                .map(SymptomNode::getName)
                .collect(Collectors.toList());

        // 相互作用
        List<MedicationDetailVO.InteractionRef> interactions = medication.getInteractions().stream()
                .map(i -> MedicationDetailVO.InteractionRef.builder()
                        .drugName(i.getGenericName())
                        .interactionType("可能存在相互作用")
                        .build())
                .collect(Collectors.toList());

        return MedicationDetailVO.builder()
                .code(medication.getCode())
                .genericName(medication.getGenericName())
                .brandName(medication.getBrandName())
                .category(medication.getCategory())
                .dosageForm(medication.getDosageForm())
                .description(medication.getDescription())
                .indications(medication.getIndications())
                .contraindications(medication.getContraindications())
                .sideEffects(sideEffects)
                .dosage(medication.getDosage())
                .precautions(medication.getPrecautions())
                .isPrescription(medication.getIsPrescription())
                .treatedDiseases(treatedDiseases)
                .relievedSymptoms(relievedSymptoms)
                .interactions(interactions)
                .build();
    }

    @Override
    public List<String> recommendExaminations(List<String> diseaseNames) {
        Set<String> examinations = new HashSet<>();
        for (String diseaseName : diseaseNames) {
            List<?> exams = examinationRepository.findExaminationsForDisease(diseaseName);
            exams.forEach(exam -> {
                // 假设返回的是Map，提取名称
                if (exam instanceof ExaminationNode) {
                    examinations.add(((ExaminationNode) exam).getName());
                }
            });
        }
        return new ArrayList<>(examinations);
    }

    @Override
    public TreatmentRecommendationVO recommendTreatment(String diseaseName, Long patientId) {
        DiseaseNode disease = diseaseRepository.findByNameContaining(diseaseName).stream()
                .findFirst().orElse(null);

        if (disease == null) {
            return null;
        }

        // 药物治疗方案
        List<String> firstLineMeds = disease.getMedications().stream()
                .limit(3)
                .map(MedicationNode::getGenericName)
                .collect(Collectors.toList());

        TreatmentRecommendationVO.MedicationPlan medicationPlan = TreatmentRecommendationVO.MedicationPlan.builder()
                .firstLineMedications(firstLineMeds)
                .secondLineMedications(new ArrayList<>())
                .description("根据病情和患者情况制定个性化用药方案")
                .build();

        // 生活方式建议
        TreatmentRecommendationVO.LifestyleAdvice lifestyleAdvice = TreatmentRecommendationVO.LifestyleAdvice.builder()
                .diet(Arrays.asList("低盐低脂饮食", "多吃蔬菜水果", "控制总热量摄入"))
                .exercise(Arrays.asList("适量运动", "每周至少3次，每次30分钟"))
                .habits(Arrays.asList("规律作息", "戒烟限酒", "保持心情愉快"))
                .avoid(Arrays.asList("避免过度劳累", "避免情绪激动"))
                .build();

        // 随访计划
        List<String> monitoringIndicators = Arrays.asList("血压", "血糖", "心率", "体重");
        List<String> examinationItems = disease.getExaminations().stream()
                .limit(5)
                .map(ExaminationNode::getName)
                .collect(Collectors.toList());

        TreatmentRecommendationVO.FollowUpPlan followUpPlan = TreatmentRecommendationVO.FollowUpPlan.builder()
                .frequency("每月一次")
                .monitoringIndicators(monitoringIndicators)
                .examinationItems(examinationItems)
                .build();

        return TreatmentRecommendationVO.builder()
                .diseaseName(disease.getName())
                .recommendationLevel(disease.getIsChronic() ? "长期规范治疗" : "规范治疗")
                .medicationPlan(medicationPlan)
                .nonPharmacologicalTherapy(Arrays.asList("物理治疗", "康复训练"))
                .lifestyleAdvice(lifestyleAdvice)
                .followUpPlan(followUpPlan)
                .precautions(Arrays.asList("遵医嘱用药", "定期复查", "注意病情变化"))
                .build();
    }

    // Helper methods

    private KnowledgeGraphVO.Node createDiseaseNode(DiseaseNode disease, String id) {
        Map<String, Object> props = new HashMap<>();
        props.put("code", disease.getCode());
        props.put("name", disease.getName());
        props.put("category", disease.getCategory());
        props.put("severity", disease.getSeverity());

        return KnowledgeGraphVO.Node.builder()
                .id(id)
                .label(disease.getName())
                .type("Disease")
                .properties(props)
                .size(20)
                .color("#ee6666")
                .build();
    }

    private KnowledgeGraphVO.Node createMedicationNode(MedicationNode medication, String id) {
        Map<String, Object> props = new HashMap<>();
        props.put("code", medication.getCode());
        props.put("genericName", medication.getGenericName());
        props.put("category", medication.getCategory());

        return KnowledgeGraphVO.Node.builder()
                .id(id)
                .label(medication.getGenericName())
                .type("Medication")
                .properties(props)
                .size(15)
                .color("#fac858")
                .build();
    }

    private KnowledgeGraphVO.Node createSymptomNode(SymptomNode symptom, String id) {
        Map<String, Object> props = new HashMap<>();
        props.put("code", symptom.getCode());
        props.put("name", symptom.getName());
        props.put("category", symptom.getCategory());
        props.put("bodyPart", symptom.getBodyPart());

        return KnowledgeGraphVO.Node.builder()
                .id(id)
                .label(symptom.getName())
                .type("Symptom")
                .properties(props)
                .size(12)
                .color("#5470c6")
                .build();
    }

    private KnowledgeGraphVO.Node createExaminationNode(ExaminationNode exam, String id) {
        Map<String, Object> props = new HashMap<>();
        props.put("code", exam.getCode());
        props.put("name", exam.getName());
        props.put("category", exam.getCategory());

        return KnowledgeGraphVO.Node.builder()
                .id(id)
                .label(exam.getName())
                .type("Examination")
                .properties(props)
                .size(15)
                .color("#73c0de")
                .build();
    }

    private PatientKnowledgeVO.HealthRiskAssessment assessHealthRisk(PatientNode patient) {
        List<String> riskFactors = new ArrayList<>();

        // 分析慢性病
        long chronicCount = patient.getDiseases().stream()
                .filter(d -> Boolean.TRUE.equals(d.getIsChronic()))
                .count();
        if (chronicCount > 0) {
            riskFactors.add("患有" + chronicCount + "种慢性病");
        }

        // 分析用药数量
        if (patient.getMedications().size() >= 5) {
            riskFactors.add("多重用药（5种及以上）");
        }

        // 分析年龄
        if (patient.getAge() != null && patient.getAge() >= 65) {
            riskFactors.add("高龄患者");
        }

        // 确定总体风险等级
        String overallRisk = "低";
        if (riskFactors.size() >= 3) {
            overallRisk = "高";
        } else if (riskFactors.size() >= 1) {
            overallRisk = "中";
        }

        List<String> precautions = Arrays.asList(
                "定期监测健康指标",
                "按时服药",
                "注意药物不良反应",
                "保持健康生活方式"
        );

        return PatientKnowledgeVO.HealthRiskAssessment.builder()
                .overallRisk(overallRisk)
                .riskFactors(riskFactors)
                .precautions(precautions)
                .followUpFrequency(chronicCount > 0 ? "每月一次" : "每季度一次")
                .build();
    }

    private List<String> generateRecommendations(PatientNode patient) {
        List<String> recommendations = new ArrayList<>();

        // 基于疾病的建议
        for (DiseaseNode disease : patient.getDiseases()) {
            if (Boolean.TRUE.equals(disease.getIsChronic())) {
                recommendations.add(disease.getName() + "需要长期规范管理");
            }
        }

        // 基于症状的建议
        for (SymptomNode symptom : patient.getSymptoms()) {
            if ("高".equals(symptom.getSeverity())) {
                recommendations.add("需要关注" + symptom.getName() + "症状");
            }
        }

        // 通用建议
        recommendations.add("保持健康生活方式");
        recommendations.add("定期复查");
        recommendations.add("遵医嘱用药");

        return recommendations;
    }
}
