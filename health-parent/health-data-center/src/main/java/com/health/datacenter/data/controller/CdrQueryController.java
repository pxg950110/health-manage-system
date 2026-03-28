package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.entity.*;
import com.health.datacenter.data.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * CDR数据查询控制器
 * 提供CDR各类数据的分页列表查询接口，匹配前端页面URL
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "CDR数据查询接口", description = "提供CDR数据的分页列表查询功能")
public class CdrQueryController {

    private final CdrLabReportRepository cdrLabReportRepository;
    private final CdrDiagnosisRepository cdrDiagnosisRepository;
    private final CdrPrescriptionRepository cdrPrescriptionRepository;
    private final CdrExamReportRepository cdrExamReportRepository;
    private final CdrInpatientVisitRepository cdrInpatientVisitRepository;
    private final CdrLabResultRepository cdrLabResultRepository;

    /**
     * 查询检验报告分页列表
     */
    @GetMapping("/cdr/lab-reports")
    @Operation(summary = "检验报告列表", description = "分页查询CDR检验报告")
    public Result<Map<String, Object>> listLabReports(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "患者EMPI") @RequestParam(required = false) String empi,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName,
            @Parameter(description = "检验类型") @RequestParam(required = false) String examType,
            @Parameter(description = "异常标识") @RequestParam(required = false) String hasAbnormal) {
        log.info("查询检验报告列表: page={}, pageSize={}, empi={}", page, pageSize, empi);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by("reportDate").descending());
        Page<CdrLabReport> pageResult = cdrLabReportRepository.findAll(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        return Result.success(result);
    }

    /**
     * 获取检验报告详情
     */
    @GetMapping("/cdr/lab-reports/{id}")
    @Operation(summary = "检验报告详情", description = "根据ID获取检验报告详情")
    public Result<CdrLabReport> getLabReportDetail(@PathVariable Long id) {
        log.info("查询检验报告详情: id={}", id);
        return cdrLabReportRepository.findById(id)
                .map(Result::success)
                .orElse(Result.notFound("检验报告不存在"));
    }

    /**
     * 查询诊断记录分页列表
     */
    @GetMapping("/cdr/diagnoses")
    @Operation(summary = "诊断记录列表", description = "分页查询CDR诊断记录")
    public Result<Map<String, Object>> listDiagnoses(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "患者EMPI") @RequestParam(required = false) String empi,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "诊断编码") @RequestParam(required = false) String diagnosisCode,
            @Parameter(description = "诊断名称") @RequestParam(required = false) String diagnosisName) {
        log.info("查询诊断记录列表: page={}, pageSize={}, empi={}", page, pageSize, empi);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by("diagnosisDate").descending());
        Page<CdrDiagnosis> pageResult = cdrDiagnosisRepository.findAll(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        return Result.success(result);
    }

    /**
     * 查询处方记录分页列表
     */
    @GetMapping("/cdr/prescriptions")
    @Operation(summary = "处方记录列表", description = "分页查询CDR处方记录")
    public Result<Map<String, Object>> listPrescriptions(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "患者EMPI") @RequestParam(required = false) String empi,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName) {
        log.info("查询处方记录列表: page={}, pageSize={}, empi={}", page, pageSize, empi);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by("prescriptionDate").descending());
        Page<CdrPrescription> pageResult = cdrPrescriptionRepository.findAll(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        return Result.success(result);
    }

    /**
     * 查询检查报告分页列表
     */
    @GetMapping("/cdr/exam-reports")
    @Operation(summary = "检查报告列表", description = "分页查询CDR检查报告")
    public Result<Map<String, Object>> listExamReports(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "患者EMPI") @RequestParam(required = false) String empi,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName,
            @Parameter(description = "检查类型") @RequestParam(required = false) String examType) {
        log.info("查询检查报告列表: page={}, pageSize={}, empi={}", page, pageSize, empi);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by("reportDate").descending());
        Page<CdrExamReport> pageResult = cdrExamReportRepository.findAll(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        return Result.success(result);
    }

    /**
     * 获取检查报告详情
     */
    @GetMapping("/cdr/exam-reports/{id}")
    @Operation(summary = "检查报告详情", description = "根据ID获取检查报告详情")
    public Result<CdrExamReport> getExamReportDetail(@PathVariable Long id) {
        log.info("查询检查报告详情: id={}", id);
        return cdrExamReportRepository.findById(id)
                .map(Result::success)
                .orElse(Result.notFound("检查报告不存在"));
    }

    /**
     * 查询住院记录分页列表
     */
    @GetMapping("/cdr/inpatient")
    @Operation(summary = "住院记录列表", description = "分页查询CDR住院记录")
    public Result<Map<String, Object>> listInpatientRecords(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "患者EMPI") @RequestParam(required = false) String empi,
            @Parameter(description = "患者ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "患者姓名") @RequestParam(required = false) String patientName) {
        log.info("查询住院记录列表: page={}, pageSize={}, empi={}", page, pageSize, empi);

        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by("admissionDate").descending());
        Page<CdrInpatientVisit> pageResult = cdrInpatientVisitRepository.findAll(pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("list", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        return Result.success(result);
    }

    /**
     * 查询检验趋势数据
     */
    @GetMapping("/cdr/lab-trend")
    @Operation(summary = "检验趋势", description = "查询患者指定检验项目的趋势数据")
    public Result<Map<String, Object>> getLabTrend(
            @Parameter(description = "患者EMPI", required = true) @RequestParam String empi,
            @Parameter(description = "项目编码") @RequestParam(required = false) String[] itemCodes,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        log.info("查询检验趋势: empi={}", empi);

        Map<String, Object> result = new HashMap<>();
        result.put("list", java.util.Collections.emptyList());
        result.put("total", 0);
        return Result.success(result);
    }
}
