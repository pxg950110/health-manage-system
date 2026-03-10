package com.health.datacenter.data.controller;

import com.health.common.context.UserContext;
import com.health.common.dto.Result;
import com.health.datacenter.data.dto.CreatePatientProfileRequest;
import com.health.datacenter.data.dto.PatientProfileDTO;
import com.health.datacenter.data.dto.UpdatePatientProfileRequest;
import com.health.datacenter.data.service.PatientProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 患者档案控制器
 */
@Slf4j
@RestController
@RequestMapping("/health/patient")
@RequiredArgsConstructor
@Tag(name = "患者档案接口", description = "患者档案管理相关接口")
@SecurityRequirement(name = "bearer-auth")
public class PatientProfileController {

    private final PatientProfileService patientProfileService;

    /**
     * 获取当前患者档案
     */
    @GetMapping("/profile")
    @Operation(summary = "获取患者档案", description = "获取当前登录用户的档案信息")
    public Result<PatientProfileDTO> getProfile() {
        PatientProfileDTO profile = patientProfileService.getProfileByUserId(UserContext.getUserId());
        return Result.success(profile);
    }

    /**
     * 创建患者档案
     */
    @PostMapping("/profile")
    @Operation(summary = "创建患者档案", description = "创建当前用户的患者档案")
    public Result<PatientProfileDTO> createProfile(@Valid @RequestBody CreatePatientProfileRequest request) {
        PatientProfileDTO profile = patientProfileService.createProfile(request);
        return Result.success("档案创建成功", profile);
    }

    /**
     * 更新患者档案
     */
    @PutMapping("/profile")
    @Operation(summary = "更新患者档案", description = "更新当前用户的患者档案")
    public Result<PatientProfileDTO> updateProfile(@Valid @RequestBody UpdatePatientProfileRequest request) {
        PatientProfileDTO profile = patientProfileService.updateProfile(request);
        return Result.success("档案更新成功", profile);
    }

    /**
     * 删除患者档案
     */
    @DeleteMapping("/profile")
    @Operation(summary = "删除患者档案", description = "删除当前用户的患者档案")
    public Result<Void> deleteProfile() {
        patientProfileService.deleteProfile();
        return Result.success();
    }
}

