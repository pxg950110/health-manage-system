package com.health.usercenter.management.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.usercenter.management.dto.AISearchRequest;
import com.health.usercenter.management.dto.AISearchResult;
import com.health.usercenter.management.dto.ChatSession;
import com.health.usercenter.management.dto.CreatePatientRequest;
import com.health.usercenter.management.dto.PatientDTO;
import com.health.usercenter.management.dto.patientimport.PatientImportProgressDTO;
import com.health.usercenter.management.dto.patientimport.PatientImportRequest;
import com.health.usercenter.management.dto.merge.*;
import com.health.usercenter.management.service.PatientService;
import com.health.usercenter.management.service.patientimport.PatientImportService;
import com.health.usercenter.management.service.merge.PatientMergeService;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "患者管理", description = "患者信息管理接口")
@RestController
@RequestMapping("/management/patients")
public class PatientController {

    private final PatientService patientService;
    private final PatientImportService patientImportService;
    private final PatientMergeService patientMergeService;

    public PatientController(PatientService patientService,
                            PatientImportService patientImportService,
                            PatientMergeService patientMergeService) {
        this.patientService = patientService;
        this.patientImportService = patientImportService;
        this.patientMergeService = patientMergeService;
    }

    @Operation(summary = "创建患者", description = "创建新的患者档案")
    @PostMapping
    public Result<PatientDTO> createPatient(@Valid @RequestBody CreatePatientRequest request) {
        PatientDTO patient = patientService.createPatient(request);
        return Result.success(patient);
    }

    @Operation(summary = "更新患者信息", description = "更新患者档案信息")
    @PutMapping("/{id}")
    public Result<PatientDTO> updatePatient(
            @Parameter(description = "患者ID") @PathVariable Long id,
            @Valid @RequestBody CreatePatientRequest request) {
        PatientDTO patient = patientService.updatePatient(id, request);
        return Result.success(patient);
    }

    @Operation(summary = "获取患者详情", description = "根据ID获取患者详细信息")
    @GetMapping("/{id}")
    public Result<PatientDTO> getPatient(@Parameter(description = "患者ID") @PathVariable Long id) {
        PatientDTO patient = patientService.getPatientById(id);
        return Result.success(patient);
    }

    @Operation(summary = "根据患者编号查询", description = "根据患者编号获取患者信息")
    @GetMapping("/no/{patientNo}")
    public Result<PatientDTO> getPatientByNo(
            @Parameter(description = "患者编号") @PathVariable String patientNo) {
        PatientDTO patient = patientService.getPatientByPatientNo(patientNo);
        return Result.success(patient);
    }

    @Operation(summary = "搜索患者", description = "多条件搜索患者列表")
    @GetMapping("/search")
    public PageResult<PatientDTO> searchPatients(
            @Parameter(description = "姓名") @RequestParam(required = false) String name,
            @Parameter(description = "患者编号") @RequestParam(required = false) String patientNo,
            @Parameter(description = "手机号") @RequestParam(required = false) String phone,
            @Parameter(description = "性别") @RequestParam(required = false) String gender,
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "风险等级") @RequestParam(required = false) String riskLevel,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "created_at") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDir) {

        // 将空字符串转换为null，便于查询处理
        if (name != null && name.trim().isEmpty()) name = null;
        if (patientNo != null && patientNo.trim().isEmpty()) patientNo = null;
        if (phone != null && phone.trim().isEmpty()) phone = null;
        if (gender != null && gender.trim().isEmpty()) gender = null;
        if (status != null && status.trim().isEmpty()) status = null;
        if (riskLevel != null && riskLevel.trim().isEmpty()) riskLevel = null;

        // Map camelCase field names to snake_case database column names
        String dbSortColumn = switch (sortBy) {
            case "createdAt" -> "created_at";
            case "updatedAt" -> "updated_at";
            case "patientNo" -> "patient_no";
            case "fullName" -> "full_name";
            case "phoneNumber" -> "phone_number";
            case "riskLevel" -> "risk_level";
            default -> sortBy;
        };

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
            Sort.by(dbSortColumn).ascending() : Sort.by(dbSortColumn).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<PatientDTO> patients = patientService.searchPatients(
            name, patientNo, phone, gender, status, riskLevel, pageable);

        return PageResult.success(patients.getContent(), patients.getTotalElements());
    }

    @Operation(summary = "按状态查询患者", description = "获取指定状态的患者列表")
    @GetMapping("/status/{status}")
    public PageResult<PatientDTO> getPatientsByStatus(
            @Parameter(description = "状态") @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PatientDTO> patients = patientService.getPatientsByStatus(status, pageable);
        return PageResult.success(patients.getContent(), patients.getTotalElements());
    }

    @Operation(summary = "按风险等级查询患者", description = "获取指定风险等级的患者列表")
    @GetMapping("/risk/{riskLevel}")
    public PageResult<PatientDTO> getPatientsByRiskLevel(
            @Parameter(description = "风险等级") @PathVariable String riskLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PatientDTO> patients = patientService.getPatientsByRiskLevel(riskLevel, pageable);
        return PageResult.success(patients.getContent(), patients.getTotalElements());
    }

    @Operation(summary = "更新患者状态", description = "更新患者状态（active/hospitalized/discharged/archived）")
    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(
            @Parameter(description = "患者ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam String status) {
        patientService.updatePatientStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "更新风险等级", description = "更新患者风险等级（low/medium/high/critical）")
    @PatchMapping("/{id}/risk-level")
    public Result<Void> updateRiskLevel(
            @Parameter(description = "患者ID") @PathVariable Long id,
            @Parameter(description = "风险等级") @RequestParam String riskLevel) {
        patientService.updatePatientRiskLevel(id, riskLevel);
        return Result.success();
    }

    @Operation(summary = "分配主治医生", description = "为患者分配主治医生")
    @PatchMapping("/{patientId}/doctor/{doctorId}")
    public Result<Void> assignDoctor(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "医生ID") @PathVariable Long doctorId) {
        patientService.assignDoctor(patientId, doctorId);
        return Result.success();
    }

    @Operation(summary = "分配责任护士", description = "为患者分配责任护士")
    @PatchMapping("/{patientId}/nurse/{nurseId}")
    public Result<Void> assignNurse(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "护士ID") @PathVariable Long nurseId) {
        patientService.assignNurse(patientId, nurseId);
        return Result.success();
    }

    @Operation(summary = "添加标签", description = "为患者添加标签")
    @PostMapping("/{patientId}/tags")
    public Result<Void> addTags(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @RequestBody List<Long> tagIds) {
        patientService.addTags(patientId, tagIds);
        return Result.success();
    }

    @Operation(summary = "移除标签", description = "移除患者标签")
    @DeleteMapping("/{patientId}/tags")
    public Result<Void> removeTags(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @RequestBody List<Long> tagIds) {
        patientService.removeTags(patientId, tagIds);
        return Result.success();
    }

    @Operation(summary = "删除患者", description = "归档患者（软删除）")
    @DeleteMapping("/{id}")
    public Result<Void> deletePatient(@Parameter(description = "患者ID") @PathVariable Long id) {
        patientService.deletePatient(id);
        return Result.success();
    }

    @Operation(summary = "患者统计", description = "获取患者统计数据")
    @GetMapping("/statistics")
    public Result<Map<String, Long>> getStatistics() {
        Map<String, Long> stats = patientService.getPatientStatistics();
        return Result.success(stats);
    }

    @Operation(summary = "生成患者编号", description = "生成新的患者编号")
    @GetMapping("/generate-no")
    public Result<String> generatePatientNo() {
        String patientNo = patientService.generatePatientNo();
        return Result.success(patientNo);
    }

    @Operation(summary = "AI语义搜索", description = "使用自然语言搜索患者，支持疾病、年龄、性别、风险等级等条件")
    @PostMapping("/ai-search")
    public Result<AISearchResult> aiSearch(@RequestBody AISearchRequest request) {
        AISearchResult result = patientService.aiSearchPatients(request);
        return Result.success(result);
    }

    @Operation(summary = "创建对话会话", description = "创建一个新的对话式检索会话")
    @PostMapping("/chat/create")
    public Result<ChatSession> createChatSession() {
        ChatSession session = patientService.createChatSession();
        return Result.success(session);
    }

    @Operation(summary = "发送对话消息", description = "向对话会话发送消息，系统会提取搜索条件")
    @PostMapping("/chat/{sessionId}/message")
    public Result<ChatSession> sendMessage(
            @Parameter(description = "会话ID") @PathVariable String sessionId,
            @Parameter(description = "用户消息") @RequestParam String message) {
        ChatSession session = patientService.processChatMessage(sessionId, message);
        return Result.success(session);
    }

    @Operation(summary = "确认并执行搜索", description = "确认提取的搜索条件并执行检索")
    @PostMapping("/chat/{sessionId}/confirm")
    public Result<ChatSession> confirmAndSearch(
            @Parameter(description = "会话ID") @PathVariable String sessionId) {
        ChatSession session = patientService.confirmAndSearch(sessionId);
        return Result.success(session);
    }

    @Operation(summary = "重置对话会话", description = "清空对话历史和搜索条件，重新开始")
    @PostMapping("/chat/{sessionId}/reset")
    public Result<ChatSession> resetChatSession(
            @Parameter(description = "会话ID") @PathVariable String sessionId) {
        ChatSession session = patientService.resetChatSession(sessionId);
        return Result.success(session);
    }


    // ==================== 批量导入相关接口 ====================

    @Operation(summary = "批量导入患者", description = "从Excel或CSV文件批量导入患者数据")
    @PostMapping("/import")
    public Result<String> importPatients(
            @Parameter(description = "上传文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "导入请求") @RequestParam(required = false) PatientImportRequest request) {
        String taskId = patientImportService.importAsync(file, request);
        return Result.success(taskId);
    }

    @Operation(summary = "获取导入进度", description = "根据任务ID获取批量导入的进度")
    @GetMapping("/import/progress/{taskId}")
    public Result<PatientImportProgressDTO> getImportProgress(
            @Parameter(description = "任务ID") @PathVariable String taskId) {
        PatientImportProgressDTO progress = patientImportService.getImportProgress(taskId);
        return Result.success(progress);
    }

    @Operation(summary = "下载导入模板", description = "下载患者导入Excel模板")
    @GetMapping("/import/template")
    public Result<String> getImportTemplate() {
        String templateUrl = patientImportService.getImportTemplateUrl();
        return Result.success(templateUrl);
    }

    @Operation(summary = "仅验证不上传", description = "验证Excel/CSV文件数据但不实际导入")
    @PostMapping("/import/validate")
    public Result<PatientImportProgressDTO> validateOnly(
            @Parameter(description = "上传文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "导入请求") @RequestParam(required = false) PatientImportRequest request) {
        PatientImportProgressDTO result = patientImportService.validateOnly(file, request);
        return Result.success(result);
    }

    @Operation(summary = "获取导入历史", description = "获取历史批量导入记录")
    @GetMapping("/import/history")
    public PageResult<PatientImportProgressDTO> getImportHistory(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        java.util.List<PatientImportProgressDTO> history = patientImportService.getImportHistory(pageable);
        return PageResult.success(history, (long) history.size());
    }


    // ==================== 患者合并相关接口 ====================

    @Operation(summary = "检测重复患者", description = "扫描系统中可能重复的患者记录")
    @PostMapping("/duplicates")
    public Result<List<DuplicateGroupDTO>> detectDuplicates(@RequestBody DuplicateCheckRequest request) {
        List<DuplicateGroupDTO> groups = patientMergeService.detectDuplicates(request);
        return Result.success(groups);
    }

    @Operation(summary = "获取患者的重复候选", description = "获取指定患者可能重复的其他患者记录")
    @GetMapping("/{id}/duplicates")
    public Result<DuplicateGroupDTO> getDuplicatesForPatient(
            @Parameter(description = "患者ID") @PathVariable Long id) {
        DuplicateGroupDTO group = patientMergeService.getDuplicatesForPatient(id);
        return Result.success(group);
    }

    @Operation(summary = "预览合并结果", description = "预览患者合并后的数据，不实际执行合并")
    @PostMapping("/merge/preview")
    public Result<MergePreviewDTO> previewMerge(@RequestBody MergeRequest request) {
        MergePreviewDTO preview = patientMergeService.previewMerge(
                request.getMasterPatientId(),
                request.getMergedPatientIds()
        );
        return Result.success(preview);
    }

    @Operation(summary = "执行患者合并", description = "将多个患者记录合并为一个")
    @PostMapping("/merge")
    public Result<Long> executeMerge(@Valid @RequestBody MergeRequest request) {
        Long logId = patientMergeService.executeMerge(request);
        return Result.success(logId);
    }

    @Operation(summary = "回滚合并", description = "撤销之前的合并操作，恢复患者数据")
    @PostMapping("/merge/rollback")
    public Result<Void> rollbackMerge(@RequestBody MergeRollbackRequest request) {
        patientMergeService.rollbackMerge(request);
        return Result.success();
    }

    @Operation(summary = "获取合并历史", description = "获取系统中的患者合并记录")
    @GetMapping("/merge/history")
    public PageResult<MergeHistoryDTO> getMergeHistory(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);
        List<MergeHistoryDTO> history = patientMergeService.getMergeHistory(pageable);
        return PageResult.success(history, (long) history.size());
    }

    @Operation(summary = "获取患者的合并历史", description = "获取指定患者相关的合并记录")
    @GetMapping("/{id}/merge/history")
    public Result<List<MergeHistoryDTO>> getMergeHistoryForPatient(
            @Parameter(description = "患者ID") @PathVariable Long id) {
        List<MergeHistoryDTO> history = patientMergeService.getMergeHistoryForPatient(id);
        return Result.success(history);
    }

    // ==================== 患者健康数据相关接口 ====================

    @Operation(summary = "获取患者慢病记录", description = "获取患者的慢性病记录列表")
    @GetMapping("/{id}/chronic-diseases")
    public Result<List<?>> getChronicDiseases(
            @Parameter(description = "患者ID") @PathVariable Long id) {
        // 临时返回空列表， 后续对接 health-data-center 的服务
        return Result.success(java.util.Collections.emptyList());
    }

    @Operation(summary = "获取患者随访记录", description = "获取患者的随访记录列表")
    @GetMapping("/{id}/follow-ups")
    public Result<List<?>> getFollowUps(
            @Parameter(description = "患者ID") @PathVariable Long id) {
        // 临时返回空列表， 后续对接 health-data-center 的服务
        return Result.success(java.util.Collections.emptyList());
    }

    @Operation(summary = "获取患者健康档案", description = "获取患者的健康档案列表")
    @GetMapping("/{id}/health-records")
    public Result<List<?>> getHealthRecords(
            @Parameter(description = "患者ID") @PathVariable Long id) {
        // 临时返回空列表， 后续对接 health-data-center 的服务
        return Result.success(java.util.Collections.emptyList());
    }
}

