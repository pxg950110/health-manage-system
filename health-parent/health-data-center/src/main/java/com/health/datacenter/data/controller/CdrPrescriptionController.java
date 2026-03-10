package com.health.datacenter.data.controller;

import com.health.common.dto.Result;
import com.health.datacenter.data.dto.CdrPrescriptionResponseDTO;
import com.health.datacenter.data.dto.CdrPrescriptionSyncDTO;
import com.health.datacenter.data.dto.MedicationListDTO;
import com.health.datacenter.data.dto.MedicationReminderDTO;
import com.health.datacenter.data.service.CdrPrescriptionSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CDR处方数据同步控制器
 * 提供处方的同步、查询、用药提醒等功能接口
 */
@Slf4j
@RestController
@RequestMapping("/api/cdr/prescription")
@RequiredArgsConstructor
@Validated
@Tag(name = "CDR处方数据同步接口", description = "提供处方的同步、查询、用药提醒和药物相互作用检测功能")
public class CdrPrescriptionController {

    private final CdrPrescriptionSyncService cdrPrescriptionSyncService;

    /**
     * 同步单条处方记录
     *
     * @param request 处方同步请求
     * @return 同步结果，包含处方详情、用药提醒和相互作用预警
     */
    @PostMapping("/sync")
    @Operation(summary = "同步单条处方记录", description = "从CDR系统同步单条处方记录，支持用药提醒计算和药物相互作用检测")
    public Result<CdrPrescriptionSyncResponse> syncPrescription(@Valid @RequestBody CdrPrescriptionSyncDTO request) {
        log.info("接收到处方同步请求: prescriptionId={}, patientId={}, drugCount={}",
                request.getPrescriptionId(), request.getPatientId(),
                request.getItems() != null ? request.getItems().size() : 0);

        CdrPrescriptionSyncService.PrescriptionSyncResult result =
                cdrPrescriptionSyncService.syncPrescription(request);

        CdrPrescriptionSyncResponse response = CdrPrescriptionSyncResponse.builder()
                .prescription(result.prescription())
                .reminders(result.reminders())
                .interactionAlerts(result.interactionAlerts())
                .drugCount(result.drugCount())
                .build();

        String message = "处方同步成功";
        if (result.interactionAlerts() != null && !result.interactionAlerts().isEmpty()) {
            message += String.format("，检测到%d个药物相互作用预警", result.interactionAlerts().size());
        }

        return Result.success(message, response);
    }

    /**
     * 批量同步处方记录
     *
     * @param requests 处方同步请求列表
     * @return 批量同步结果
     */
    @PostMapping("/batch-sync")
    @Operation(summary = "批量同步处方记录", description = "从CDR系统批量同步处方记录")
    public Result<BatchPrescriptionSyncResponse> batchSyncPrescription(
            @Valid @RequestBody List<CdrPrescriptionSyncDTO> requests) {
        log.info("接收到批量处方同步请求: totalCount={}", requests.size());

        if (requests.isEmpty()) {
            return Result.validationError("同步请求列表不能为空");
        }

        if (requests.size() > 100) {
            return Result.validationError("单次批量同步数量不能超过100条");
        }

        CdrPrescriptionSyncService.BatchPrescriptionSyncResult result =
                cdrPrescriptionSyncService.batchSyncPrescription(requests);

        BatchPrescriptionSyncResponse response = BatchPrescriptionSyncResponse.builder()
                .totalCount(result.totalCount())
                .successCount(result.successCount())
                .failureCount(result.failureCount())
                .errorMessages(result.errorMessages())
                .build();

        if (result.failureCount() == 0) {
            return Result.success("批量同步全部成功", response);
        } else if (result.successCount() == 0) {
            return Result.error(500, "批量同步全部失败");
        } else {
            return Result.success(
                    String.format("批量同步完成，成功%d条，失败%d条",
                            result.successCount(), result.failureCount()),
                    response
            );
        }
    }

    /**
     * 查询患者处方历史
     *
     * @param patientId 患者ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 处方列表
     */
    @GetMapping("/patient/{patientId}")
    @Operation(summary = "查询患者处方历史", description = "根据患者ID查询处方历史记录，按处方日期降序排列")
    public Result<List<CdrPrescriptionResponseDTO>> getPatientPrescriptionHistory(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId,
            @Parameter(description = "开始日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期")
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        log.info("查询患者处方历史: patientId={}, startDate={}, endDate={}",
                patientId, startDate, endDate);

        List<CdrPrescriptionResponseDTO> prescriptions =
                cdrPrescriptionSyncService.getPatientPrescriptionHistory(patientId, startDate, endDate);

        return Result.success(prescriptions);
    }

    /**
     * 获取处方详情
     *
     * @param prescriptionId 处方ID
     * @return 处方详情（包含药品列表）
     */
    @GetMapping("/{prescriptionId}")
    @Operation(summary = "获取处方详情", description = "根据处方ID获取处方详细信息，包含所有药品明细")
    public Result<CdrPrescriptionResponseDTO> getPrescriptionDetail(
            @Parameter(description = "处方ID", required = true)
            @PathVariable String prescriptionId) {
        log.info("查询处方详情: prescriptionId={}", prescriptionId);

        CdrPrescriptionResponseDTO prescription =
                cdrPrescriptionSyncService.getPrescriptionDetail(prescriptionId);

        return Result.success(prescription);
    }

    /**
     * 获取患者当前有效处方
     *
     * @param patientId 患者ID
     * @return 当前有效处方列表
     */
    @GetMapping("/patient/{patientId}/current")
    @Operation(summary = "获取患者当前有效处方", description = "获取患者当前有效的处方列表（未过期的已发药处方）")
    public Result<List<CdrPrescriptionResponseDTO>> getCurrentPrescriptions(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId) {
        log.info("查询患者当前有效处方: patientId={}", patientId);

        List<CdrPrescriptionResponseDTO> prescriptions =
                cdrPrescriptionSyncService.getCurrentPrescriptions(patientId);

        return Result.success(prescriptions);
    }

    /**
     * 获取患者用药清单
     *
     * @param patientId 患者ID
     * @return 用药清单
     */
    @GetMapping("/patient/{patientId}/medications")
    @Operation(summary = "获取患者用药清单", description = "获取患者当前正在使用的用药清单，包含用药提醒摘要")
    public Result<MedicationListDTO> getPatientMedicationList(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId) {
        log.info("查询患者用药清单: patientId={}", patientId);

        MedicationListDTO medicationList = cdrPrescriptionSyncService.getPatientMedicationList(patientId);

        return Result.success(medicationList);
    }

    /**
     * 获取患者用药提醒列表
     *
     * @param patientId 患者ID
     * @return 用药提醒列表
     */
    @GetMapping("/patient/{patientId}/reminders")
    @Operation(summary = "获取患者用药提醒列表", description = "获取患者的用药提醒信息")
    public Result<List<MedicationReminderDTO>> getPatientMedicationReminders(
            @Parameter(description = "患者ID", required = true)
            @PathVariable String patientId) {
        log.info("查询患者用药提醒: patientId={}", patientId);

        List<MedicationReminderDTO> reminders =
                cdrPrescriptionSyncService.getPatientMedicationReminders(patientId);

        return Result.success(reminders);
    }

    /**
     * 删除处方记录
     *
     * @param prescriptionId 处方ID
     * @return 删除结果
     */
    @DeleteMapping("/{prescriptionId}")
    @Operation(summary = "删除处方记录", description = "根据处方ID删除处方及相关药品明细")
    public Result<Void> deletePrescription(
            @Parameter(description = "处方ID", required = true)
            @PathVariable String prescriptionId) {
        log.info("删除处方记录: prescriptionId={}", prescriptionId);

        cdrPrescriptionSyncService.deletePrescription(prescriptionId);

        return Result.success("处方记录删除成功", null);
    }

    // ==================== 响应DTO ====================

    /**
     * 处方同步响应
     */
    public record CdrPrescriptionSyncResponse(
            CdrPrescriptionResponseDTO prescription,
            List<MedicationReminderDTO> reminders,
            List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> interactionAlerts,
            Integer drugCount
    ) {
        public static CdrPrescriptionSyncResponseBuilder builder() {
            return new CdrPrescriptionSyncResponseBuilder();
        }

        public static class CdrPrescriptionSyncResponseBuilder {
            private CdrPrescriptionResponseDTO prescription;
            private List<MedicationReminderDTO> reminders;
            private List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> interactionAlerts;
            private Integer drugCount;

            public CdrPrescriptionSyncResponseBuilder prescription(CdrPrescriptionResponseDTO prescription) {
                this.prescription = prescription;
                return this;
            }

            public CdrPrescriptionSyncResponseBuilder reminders(List<MedicationReminderDTO> reminders) {
                this.reminders = reminders;
                return this;
            }

            public CdrPrescriptionSyncResponseBuilder interactionAlerts(
                    List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> interactionAlerts) {
                this.interactionAlerts = interactionAlerts;
                return this;
            }

            public CdrPrescriptionSyncResponseBuilder drugCount(Integer drugCount) {
                this.drugCount = drugCount;
                return this;
            }

            public CdrPrescriptionSyncResponse build() {
                return new CdrPrescriptionSyncResponse(prescription, reminders, interactionAlerts, drugCount);
            }
        }
    }

    /**
     * 批量处方同步响应
     */
    public record BatchPrescriptionSyncResponse(
            int totalCount,
            int successCount,
            int failureCount,
            List<String> errorMessages
    ) {
        public static BatchPrescriptionSyncResponseBuilder builder() {
            return new BatchPrescriptionSyncResponseBuilder();
        }

        public static class BatchPrescriptionSyncResponseBuilder {
            private int totalCount;
            private int successCount;
            private int failureCount;
            private List<String> errorMessages;

            public BatchPrescriptionSyncResponseBuilder totalCount(int totalCount) {
                this.totalCount = totalCount;
                return this;
            }

            public BatchPrescriptionSyncResponseBuilder successCount(int successCount) {
                this.successCount = successCount;
                return this;
            }

            public BatchPrescriptionSyncResponseBuilder failureCount(int failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public BatchPrescriptionSyncResponseBuilder errorMessages(List<String> errorMessages) {
                this.errorMessages = errorMessages;
                return this;
            }

            public BatchPrescriptionSyncResponse build() {
                return new BatchPrescriptionSyncResponse(totalCount, successCount, failureCount, errorMessages);
            }
        }
    }
}
