package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.service.PatientRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/patient-records")
@RequiredArgsConstructor
@Tag(name = "患者记录", description = "患者体检、门诊、住院记录管理")
public class PatientRecordController {

    private final PatientRecordService patientRecordService;

    @GetMapping("/exams/empi/{empiId}")
    @Operation(summary = "根据EMPI ID获取体检记录列表")
    public Result<List<HealthExamDTO>> getExamsByEmpiId(@PathVariable Long empiId) {
        List<HealthExamDTO> exams = patientRecordService.getExamsByEmpiId(empiId);
        return Result.success(exams);
    }

    @GetMapping("/exams/{id}")
    @Operation(summary = "根据ID获取体检记录详情")
    public Result<HealthExamDTO> getExamById(@PathVariable Long id) {
        HealthExamDTO exam = patientRecordService.getExamById(id);
        if (exam == null) {
            return Result.notFound("体检记录不存在");
        }
        return Result.success(exam);
    }

    @GetMapping("/exams/{examId}/exam-results")
    @Operation(summary = "获取体检检查结果")
    public Result<List<HealthExamExamResultDTO>> getExamResults(@PathVariable Long examId) {
        List<HealthExamExamResultDTO> results = patientRecordService.getExamResults(examId);
        return Result.success(results);
    }

    @GetMapping("/exams/{examId}/lab-results")
    @Operation(summary = "获取体检检验结果")
    public Result<List<HealthExamLabResultDTO>> getLabResults(@PathVariable Long examId) {
        List<HealthExamLabResultDTO> results = patientRecordService.getLabResults(examId);
        return Result.success(results);
    }

    @GetMapping("/visits/empi/{empiId}")
    @Operation(summary = "根据EMPI ID获取门诊就诊记录列表")
    public Result<List<OutpatientVisitDTO>> getVisitsByEmpiId(@PathVariable Long empiId) {
        List<OutpatientVisitDTO> visits = patientRecordService.getVisitsByEmpiId(empiId);
        return Result.success(visits);
    }

    @GetMapping("/visits/{id}")
    @Operation(summary = "根据ID获取门诊就诊记录详情")
    public Result<OutpatientVisitDTO> getVisitById(@PathVariable Long id) {
        OutpatientVisitDTO visit = patientRecordService.getVisitById(id);
        if (visit == null) {
            return Result.notFound("门诊就诊记录不存在");
        }
        return Result.success(visit);
    }

    @GetMapping("/admissions/empi/{empiId}")
    @Operation(summary = "根据EMPI ID获取住院记录列表")
    public Result<List<InpatientAdmissionDTO>> getAdmissionsByEmpiId(@PathVariable Long empiId) {
        List<InpatientAdmissionDTO> admissions = patientRecordService.getAdmissionsByEmpiId(empiId);
        return Result.success(admissions);
    }

    @GetMapping("/admissions/current/{empiId}")
    @Operation(summary = "获取当前住院记录")
    public Result<InpatientAdmissionDTO> getCurrentAdmission(@PathVariable Long empiId) {
        InpatientAdmissionDTO admission = patientRecordService.getCurrentAdmission(empiId);
        if (admission == null) {
            return Result.notFound("无当前住院记录");
        }
        return Result.success(admission);
    }
}
