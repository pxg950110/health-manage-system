package com.health.intelligence.knowledge.service;

import com.health.intelligence.knowledge.vo.*;

import java.util.List;

/**
 * 知识图谱服务接口
 */
public interface KnowledgeGraphService {

    /**
     * 获取患者的完整知识图谱
     * @param patientId 患者ID
     * @param depth 深度（关联层级）
     * @return 知识图谱数据
     */
    KnowledgeGraphVO getPatientKnowledgeGraph(Long patientId, Integer depth);

    /**
     * 根据症状分析可能的疾病
     * @param symptoms 症状列表
     * @return 疾病分析结果列表
     */
    List<DiseaseAnalysisVO> analyzeDiseasesBySymptoms(List<String> symptoms);

    /**
     * 检查药物相互作用
     * @param medications 药物列表
     * @return 药物相互作用分析结果
     */
    List<MedicationInteractionVO> checkMedicationInteractions(List<String> medications);

    /**
     * 获取患者的健康知识概览
     * @param patientId 患者ID
     * @return 患者知识概览
     */
    PatientKnowledgeVO getPatientKnowledgeOverview(Long patientId);

    /**
     * 搜索疾病
     * @param keyword 搜索关键词
     * @return 疾病列表
     */
    List<?> searchDiseases(String keyword);

    /**
     * 搜索药物
     * @param keyword 搜索关键词
     * @return 药物列表
     */
    List<?> searchMedications(String keyword);

    /**
     * 搜索症状
     * @param keyword 搜索关键词
     * @return 症状列表
     */
    List<?> searchSymptoms(String keyword);

    /**
     * 获取疾病详情
     * @param diseaseName 疾病名称
     * @return 疾病详情
     */
    DiseaseDetailVO getDiseaseDetail(String diseaseName);

    /**
     * 获取药物详情
     * @param medicationName 药物名称
     * @return 药物详情
     */
    MedicationDetailVO getMedicationDetail(String medicationName);

    /**
     * 推荐相关检查
     * @param diseaseNames 疾病名称列表
     * @return 推荐的检查项目
     */
    List<String> recommendExaminations(List<String> diseaseNames);

    /**
     * 推荐治疗方案
     * @param diseaseName 疾病名称
     * @param patientId 患者ID（可选，用于个性化推荐）
     * @return 治疗建议
     */
    TreatmentRecommendationVO recommendTreatment(String diseaseName, Long patientId);
}
