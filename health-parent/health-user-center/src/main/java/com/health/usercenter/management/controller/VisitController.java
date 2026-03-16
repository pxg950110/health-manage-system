package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.dto.CreateVisitRequest;
import com.health.usercenter.management.dto.VisitDTO;
import com.health.usercenter.management.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "就诊管理", description = "就诊记录管理接口")
@RestController
@RequestMapping("/management/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VisitService visitService;

    @Operation(summary = "获取患者就诊列表", description = "获取患者的所有就诊记录，按就诊日期倒序排列")
    @GetMapping("/patient/{patientId}")
    public Result<List<VisitDTO>> getVisitsByPatientId(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        List<VisitDTO> visits = visitService.getVisitsByPatientId(patientId);
        return Result.success(visits);
    }

    @Operation(summary = "获取当前就诊", description = "获取患者的当前（最新）就诊记录")
    @GetMapping("/patient/{patientId}/current")
    public Result<VisitDTO> getCurrentVisit(
            @Parameter(description = "患者ID") @PathVariable Long patientId) {
        VisitDTO visit = visitService.getCurrentVisit(patientId);
        return Result.success(visit);
    }

    @Operation(summary = "创建就诊记录", description = "为患者创建新的就诊记录")
    @PostMapping
    public Result<VisitDTO> createVisit(@Valid @RequestBody CreateVisitRequest request) {
        VisitDTO visit = visitService.createVisit(request);
        return Result.success(visit);
    }

    @Operation(summary = "更新就诊记录", description = "更新就诊记录信息")
    @PutMapping("/{id}")
    public Result<VisitDTO> updateVisit(
            @Parameter(description = "就诊记录ID") @PathVariable Long id,
            @Valid @RequestBody CreateVisitRequest request) {
        VisitDTO visit = visitService.updateVisit(id, request);
        return Result.success(visit);
    }

    @Operation(summary = "获取就诊记录详情", description = "根据ID获取就诊记录详细信息")
    @GetMapping("/{id}")
    public Result<VisitDTO> getVisitById(
            @Parameter(description = "就诊记录ID") @PathVariable Long id) {
        VisitDTO visit = visitService.getVisitById(id);
        return Result.success(visit);
    }

    @Operation(summary = "根据就诊号查询", description = "根据就诊号获取就诊记录信息")
    @GetMapping("/no/{visitNo}")
    public Result<VisitDTO> getVisitByVisitNo(
            @Parameter(description = "就诊号") @PathVariable String visitNo) {
        VisitDTO visit = visitService.getVisitByVisitNo(visitNo);
        return Result.success(visit);
    }

    @Operation(summary = "删除就诊记录", description = "删除就诊记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteVisit(
            @Parameter(description = "就诊记录ID") @PathVariable Long id) {
        visitService.deleteVisit(id);
        return Result.success();
    }

    @Operation(summary = "更新就诊状态", description = "更新就诊状态（active/hospitalized/discharged/archived）")
    @PatchMapping("/{id}/status")
    public Result<VisitDTO> updateVisitStatus(
            @Parameter(description = "就诊记录ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam String status) {
        VisitDTO visit = visitService.updateVisitStatus(id, status);
        return Result.success(visit);
    }

    @Operation(summary = "生成就诊号", description = "生成新的就诊号")
    @GetMapping("/generate-no")
    public Result<String> generateVisitNo() {
        String visitNo = visitService.generateVisitNo();
        return Result.success(visitNo);
    }
}
