package com.health.management.controller;

import com.health.health.common.dto.PageResult;
import com.health.health.common.dto.Result;
import com.health.management.dto.AISearchRequest;
import com.health.management.dto.AISearchResult;
import com.health.management.dto.CreatePatientRequest;
import com.health.management.dto.PatientDTO;
import com.health.management.service.PatientService;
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
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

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
            @Parameter(description = "状态") @RequestParam(required = false) String status,
            @Parameter(description = "风险等级") @RequestParam(required = false) String riskLevel,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDir) {

        // 将空字符串转换为null，便于查询处理
        if (name != null && name.trim().isEmpty()) name = null;
        if (patientNo != null && patientNo.trim().isEmpty()) patientNo = null;
        if (phone != null && phone.trim().isEmpty()) phone = null;
        if (status != null && status.trim().isEmpty()) status = null;
        if (riskLevel != null && riskLevel.trim().isEmpty()) riskLevel = null;

        Sort sort = sortDir.equalsIgnoreCase("asc") ?
            Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<PatientDTO> patients = patientService.searchPatients(
            name, patientNo, phone, status, riskLevel, pageable);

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
}
