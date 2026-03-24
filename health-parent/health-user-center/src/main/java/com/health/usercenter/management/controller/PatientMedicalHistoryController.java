package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.MedicalHistoryDTO;
import com.health.usercenter.management.service.PatientMedicalHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者病史管理Controller
 */
@Tag(name = "患者病史管理", description = "患者病史（既往病史、手术史、住院史等）管理接口")
@RestController
@RequestMapping("/management/patients/{patientId}/medical-history")
@RequiredArgsConstructor
public class PatientMedicalHistoryController {

    private final PatientMedicalHistoryService medicalHistoryService;

    @Operation(summary = "获取患者病史列表", description = "获取指定患者的所有病史记录")
    @GetMapping
    public Result<List<MedicalHistoryDTO>> list(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "病史类型") @RequestParam(required = false) String historyType) {

        List<MedicalHistoryDTO> histories;
        if (historyType != null && !historyType.isEmpty()) {
            histories = medicalHistoryService.getByPatientIdAndType(patientId, historyType);
        } else {
            histories = medicalHistoryService.getByPatientId(patientId);
        }
        return Result.success(histories);
    }

    @Operation(summary = "获取病史详情", description = "根据ID获取病史详细信息")
    @GetMapping("/{id}")
    public Result<MedicalHistoryDTO> getById(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "病史ID") @PathVariable Long id) {

        MedicalHistoryDTO history = medicalHistoryService.getById(id);
        return Result.success(history);
    }

    @Operation(summary = "创建病史记录", description = "为患者创建新的病史记录")
    @PostMapping
    public Result<MedicalHistoryDTO> create(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Valid @RequestBody MedicalHistoryDTO dto) {

        MedicalHistoryDTO created = medicalHistoryService.create(patientId, dto);
        return Result.success(created);
    }

    @Operation(summary = "更新病史记录", description = "更新指定的病史记录")
    @PutMapping("/{id}")
    public Result<MedicalHistoryDTO> update(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "病史ID") @PathVariable Long id,
            @Valid @RequestBody MedicalHistoryDTO dto) {

        MedicalHistoryDTO updated = medicalHistoryService.update(id, dto);
        return Result.success(updated);
    }

    @Operation(summary = "删除病史记录", description = "删除指定的病史记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "病史ID") @PathVariable Long id) {

        medicalHistoryService.delete(id);
        return Result.success();
    }

    @Operation(summary = "批量删除病史", description = "删除患者的所有病史记录")
    @DeleteMapping
    public Result<Void> deleteAll(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {

        medicalHistoryService.deleteByPatientId(patientId);
        return Result.success();
    }

    @Operation(summary = "统计病史数量", description = "统计指定患者的病史记录数量")
    @GetMapping("/count")
    public Result<Long> count(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {

        long count = medicalHistoryService.countByPatientId(patientId);
        return Result.success(count);
    }
}
