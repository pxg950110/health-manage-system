package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.AllergyDTO;
import com.health.usercenter.management.service.PatientAllergyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者过敏史管理Controller
 */
@Tag(name = "患者过敏史管理", description = "患者过敏史（药物过敏、食物过敏等）管理接口")
@RestController
@RequestMapping("/management/patients/{patientId}/allergies")
@RequiredArgsConstructor
public class PatientAllergyController {

    private final PatientAllergyService allergyService;

    @Operation(summary = "获取患者过敏史列表", description = "获取指定患者的所有过敏史记录，按严重程度降序")
    @GetMapping
    public Result<List<AllergyDTO>> list(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "过敏原类型(drug/food/environmental/other)") @RequestParam(required = false) String allergenType) {

        List<AllergyDTO> allergies;
        if (allergenType != null && !allergenType.isEmpty()) {
            allergies = allergyService.getByPatientIdAndType(patientId, allergenType);
        } else {
            allergies = allergyService.getByPatientId(patientId);
        }
        return Result.success(allergies);
    }

    @Operation(summary = "获取过敏史详情", description = "根据ID获取过敏史详细信息")
    @GetMapping("/{id}")
    public Result<AllergyDTO> getById(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "过敏史ID") @PathVariable Long id) {

        AllergyDTO allergy = allergyService.getById(id);
        return Result.success(allergy);
    }

    @Operation(summary = "创建过敏史记录", description = "为患者创建新的过敏史记录")
    @PostMapping
    public Result<AllergyDTO> create(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Valid @RequestBody AllergyDTO dto) {

        AllergyDTO created = allergyService.create(patientId, dto);
        return Result.success(created);
    }

    @Operation(summary = "更新过敏史记录", description = "更新指定的过敏史记录")
    @PutMapping("/{id}")
    public Result<AllergyDTO> update(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "过敏史ID") @PathVariable Long id,
            @Valid @RequestBody AllergyDTO dto) {

        AllergyDTO updated = allergyService.update(id, dto);
        return Result.success(updated);
    }

    @Operation(summary = "删除过敏史记录", description = "删除指定的过敏史记录")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "过敏史ID") @PathVariable Long id) {

        allergyService.delete(id);
        return Result.success();
    }

    @Operation(summary = "批量删除过敏史", description = "删除患者的所有过敏史记录")
    @DeleteMapping
    public Result<Void> deleteAll(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {

        allergyService.deleteByPatientId(patientId);
        return Result.success();
    }

    @Operation(summary = "统计过敏史数量", description = "统计指定患者的过敏史记录数量")
    @GetMapping("/count")
    public Result<Long> count(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {

        long count = allergyService.countByPatientId(patientId);
        return Result.success(count);
    }

    @Operation(summary = "检查过敏原", description = "检查患者是否对某种过敏原过敏")
    @GetMapping("/check")
    public Result<Boolean> checkAllergy(
            @Parameter(description = "患者ID") @PathVariable Long patientId,
            @Parameter(description = "过敏原名称") @RequestParam String allergenName) {

        boolean exists = allergyService.existsAllergy(patientId, allergenName);
        return Result.success(exists);
    }
}
