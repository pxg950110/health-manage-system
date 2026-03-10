package com.health.datacenter.data.controller;

import com.health.common.context.UserContext;
import com.health.common.dto.Result;
import com.health.datacenter.data.dto.CreatePatientDiseaseRequest;
import com.health.datacenter.data.dto.PatientDiseaseDTO;
import com.health.datacenter.data.service.DiseaseRelationService;
import com.health.datacenter.data.service.PatientDiseaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 患者疾病记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/patient")
@RequiredArgsConstructor
@Tag(name = "患者疾病接口", description = "患者疾病记录管理相关接口")
@SecurityRequirement(name = "bearer-auth")
public class PatientDiseaseController {

    private final PatientDiseaseService patientDiseaseService;
    private final DiseaseRelationService diseaseRelationService;

    /**
     * 获取患者的所有疾病记录
     */
    @GetMapping("/diseases")
    @Operation(summary = "获取患者疾病记录", description = "获取当前用户的所有疾病记录")
    public Result<List<PatientDiseaseDTO>> getPatientDiseases() {
        List<PatientDiseaseDTO> diseases = patientDiseaseService.getPatientDiseases();
        return Result.success(diseases);
    }

    /**
     * 获取患者的活动性疾病
     */
    @GetMapping("/diseases/active")
    @Operation(summary = "获取活动性疾病", description = "获取当前用户的活动性疾病记录")
    public Result<List<PatientDiseaseDTO>> getActiveDiseases() {
        List<PatientDiseaseDTO> diseases = patientDiseaseService.getActiveDiseases();
        return Result.success(diseases);
    }

    /**
     * 添加患者疾病记录
     */
    @PostMapping("/diseases")
    @Operation(summary = "添加疾病记录", description = "为当前用户添加疾病记录")
    public Result<PatientDiseaseDTO> addPatientDisease(@Valid @RequestBody CreatePatientDiseaseRequest request) {
        PatientDiseaseDTO patientDisease = patientDiseaseService.addPatientDisease(request);
        return Result.success("疾病记录添加成功", patientDisease);
    }

    /**
     * 更新患者疾病记录
     */
    @PutMapping("/diseases/{id}")
    @Operation(summary = "更新疾病记录", description = "更新指定的疾病记录")
    public Result<PatientDiseaseDTO> updatePatientDisease(
            @Parameter(description = "疾病记录ID") @PathVariable Long id,
            @Valid @RequestBody CreatePatientDiseaseRequest request) {
        PatientDiseaseDTO patientDisease = patientDiseaseService.updatePatientDisease(id, request);
        return Result.success("疾病记录更新成功", patientDisease);
    }

    /**
     * 停用患者疾病记录
     */
    @DeleteMapping("/diseases/{id}")
    @Operation(summary = "停用疾病记录", description = "停用指定的疾病记录")
    public Result<Void> deactivatePatientDisease(
            @Parameter(description = "疾病记录ID") @PathVariable Long id) {
        patientDiseaseService.deactivatePatientDisease(id);
        return Result.success();
    }
}

