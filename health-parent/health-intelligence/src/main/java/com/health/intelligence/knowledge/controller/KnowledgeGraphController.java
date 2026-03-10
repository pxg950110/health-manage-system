package com.health.intelligence.knowledge.controller;

import com.health.intelligence.knowledge.service.KnowledgeGraphService;
import com.health.intelligence.knowledge.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 知识图谱Controller
 */
@Tag(name = "Knowledge Graph", description = "健康知识图谱API")
@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeGraphController {

    private final KnowledgeGraphService knowledgeGraphService;

    @Operation(summary = "获取患者知识图谱", description = "获取患者的完整健康知识图谱数据")
    @GetMapping("/graph/patient/{patientId}")
    public ResponseEntity<ApiResponse<KnowledgeGraphVO>> getPatientKnowledgeGraph(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "关联深度") @RequestParam(defaultValue = "1") Integer depth) {
        KnowledgeGraphVO graph = knowledgeGraphService.getPatientKnowledgeGraph(patientId, depth);
        return ResponseEntity.ok(ApiResponse.success(graph));
    }

    @Operation(summary = "根据症状分析疾病", description = "根据输入的症状列表分析可能的疾病")
    @PostMapping("/analyze/diseases")
    public ResponseEntity<ApiResponse<List<DiseaseAnalysisVO>>> analyzeDiseasesBySymptoms(
            @RequestBody @Valid SymptomAnalysisRequest request) {
        List<DiseaseAnalysisVO> result = knowledgeGraphService.analyzeDiseasesBySymptoms(request.getSymptoms());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "检查药物相互作用", description = "检查多个药物之间的相互作用")
    @PostMapping("/analyze/medication-interactions")
    public ResponseEntity<ApiResponse<List<MedicationInteractionVO>>> checkMedicationInteractions(
            @RequestBody @Valid MedicationInteractionRequest request) {
        List<MedicationInteractionVO> result = knowledgeGraphService.checkMedicationInteractions(request.getMedications());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "获取患者知识概览", description = "获取患者的健康知识概览")
    @GetMapping("/overview/patient/{patientId}")
    public ResponseEntity<ApiResponse<PatientKnowledgeVO>> getPatientKnowledgeOverview(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        PatientKnowledgeVO overview = knowledgeGraphService.getPatientKnowledgeOverview(patientId);
        if (overview == null) {
            return ResponseEntity.ok(ApiResponse.error("患者不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(overview));
    }

    @Operation(summary = "搜索疾病", description = "根据关键词搜索疾病")
    @GetMapping("/search/diseases")
    public ResponseEntity<ApiResponse<List<?>>> searchDiseases(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<?> result = knowledgeGraphService.searchDiseases(keyword);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "搜索药物", description = "根据关键词搜索药物")
    @GetMapping("/search/medications")
    public ResponseEntity<ApiResponse<List<?>>> searchMedications(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<?> result = knowledgeGraphService.searchMedications(keyword);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "搜索症状", description = "根据关键词搜索症状")
    @GetMapping("/search/symptoms")
    public ResponseEntity<ApiResponse<List<?>>> searchSymptoms(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<?> result = knowledgeGraphService.searchSymptoms(keyword);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "获取疾病详情", description = "获取指定疾病的详细信息")
    @GetMapping("/disease/{name}")
    public ResponseEntity<ApiResponse<DiseaseDetailVO>> getDiseaseDetail(
            @Parameter(description = "疾病名称") @PathVariable String name) {
        DiseaseDetailVO detail = knowledgeGraphService.getDiseaseDetail(name);
        if (detail == null) {
            return ResponseEntity.ok(ApiResponse.error("疾病不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(detail));
    }

    @Operation(summary = "获取药物详情", description = "获取指定药物的详细信息")
    @GetMapping("/medication/{name}")
    public ResponseEntity<ApiResponse<MedicationDetailVO>> getMedicationDetail(
            @Parameter(description = "药物名称") @PathVariable String name) {
        MedicationDetailVO detail = knowledgeGraphService.getMedicationDetail(name);
        if (detail == null) {
            return ResponseEntity.ok(ApiResponse.error("药物不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(detail));
    }

    @Operation(summary = "推荐检查项目", description = "根据疾病列表推荐相关检查")
    @PostMapping("/recommend/examinations")
    public ResponseEntity<ApiResponse<List<String>>> recommendExaminations(
            @RequestBody @Valid ExaminationRecommendationRequest request) {
        List<String> result = knowledgeGraphService.recommendExaminations(request.getDiseaseNames());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(summary = "推荐治疗方案", description = "为指定疾病推荐治疗方案")
    @GetMapping("/recommend/treatment")
    public ResponseEntity<ApiResponse<TreatmentRecommendationVO>> recommendTreatment(
            @Parameter(description = "疾病名称") @RequestParam String diseaseName,
            @Parameter(description = "患者ID（可选）") @RequestParam(required = false) Long patientId) {
        TreatmentRecommendationVO result = knowledgeGraphService.recommendTreatment(diseaseName, patientId);
        if (result == null) {
            return ResponseEntity.ok(ApiResponse.error("疾病不存在"));
        }
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /**
     * 症状分析请求
     */
    public static class SymptomAnalysisRequest {
        private List<String> symptoms;

        public List<String> getSymptoms() {
            return symptoms;
        }

        public void setSymptoms(List<String> symptoms) {
            this.symptoms = symptoms;
        }
    }

    /**
     * 药物相互作用检查请求
     */
    public static class MedicationInteractionRequest {
        private List<String> medications;

        public List<String> getMedications() {
            return medications;
        }

        public void setMedications(List<String> medications) {
            this.medications = medications;
        }
    }

    /**
     * 检查推荐请求
     */
    public static class ExaminationRecommendationRequest {
        private List<String> diseaseNames;

        public List<String> getDiseaseNames() {
            return diseaseNames;
        }

        public void setDiseaseNames(List<String> diseaseNames) {
            this.diseaseNames = diseaseNames;
        }
    }
}
