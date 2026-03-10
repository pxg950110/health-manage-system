package com.health.datacenter.data.service.impl;

import com.health.common.exception.BusinessException;
import com.health.datacenter.data.dto.*;
import com.health.datacenter.data.entity.CdrPatientMaster;
import com.health.datacenter.data.entity.CdrPrescription;
import com.health.datacenter.data.entity.CdrPrescriptionItem;
import com.health.datacenter.data.repository.CdrPatientMasterRepository;
import com.health.datacenter.data.repository.CdrPrescriptionItemRepository;
import com.health.datacenter.data.repository.CdrPrescriptionRepository;
import com.health.datacenter.data.service.CdrPrescriptionSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CDR处方同步服务实现类
 * 提供处方的同步、验证、查询、用药提醒计算和药物相互作用检测等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CdrPrescriptionSyncServiceImpl implements CdrPrescriptionSyncService {

    private final CdrPrescriptionRepository cdrPrescriptionRepository;
    private final CdrPrescriptionItemRepository cdrPrescriptionItemRepository;
    private final CdrPatientMasterRepository cdrPatientMasterRepository;

    private static final DateTimeFormatter ID_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    // 药物相互作用检测规则（基础版）
    private static final Map<String, List<String>> DRUG_INTERACTIONS = new HashMap<>();
    private static final Map<String, String> CONTRAINDICATION_DRUGS = new HashMap<>();

    static {
        // 初始化药物相互作用规则
        // 抗凝药与抗血小板药物
        DRUG_INTERACTIONS.put("B01AA", List.of("B01AC")); // 华法林与阿司匹林

        // ACE抑制剂与保钾利尿剂
        DRUG_INTERACTIONS.put("C09AA", List.of("C03DA")); // 可能导致高钾血症

        // β受体阻滞剂与钙通道阻滞剂
        DRUG_INTERACTIONS.put("C07AA", List.of("C08DA")); // 心动过缓风险

        // 禁忌药物
        CONTRAINDICATION_DRUGS.put("B01AA03", "B01AA03"); // 华法林与自身重复
    }

    @Override
    @Transactional
    public PrescriptionSyncResult syncPrescription(CdrPrescriptionSyncDTO request) {
        log.info("开始同步处方记录: prescriptionId={}, patientId={}, drugCount={}",
                request.getPrescriptionId(), request.getPatientId(),
                request.getItems() != null ? request.getItems().size() : 0);

        // 1. 验证患者是否存在
        CdrPatientMaster patient = validatePatientExists(request.getPatientId());

        // 2. 检查是否重复
        if (isDuplicatePrescription(request.getPrescriptionId())) {
            log.warn("检测到重复处方: prescriptionId={}", request.getPrescriptionId());
            CdrPrescription existingPrescription = cdrPrescriptionRepository
                    .findByPrescriptionId(request.getPrescriptionId())
                    .orElseThrow(() -> new BusinessException("处方数据不一致"));

            List<CdrPrescriptionItem> existingItems = cdrPrescriptionItemRepository
                    .findByPrescriptionIdAndDeletedFalse(request.getPrescriptionId());

            List<MedicationReminderDTO> reminders = new ArrayList<>();
            if (Boolean.TRUE.equals(request.getCalculateReminder())) {
                reminders = calculateMedicationReminders(request.getPatientId(), request.getPrescriptionId());
            }

            return buildSyncResult(existingPrescription, existingItems, reminders, new ArrayList<>());
        }

        // 3. 创建处方记录
        CdrPrescription prescription = convertToEntity(request);
        CdrPrescription savedPrescription = cdrPrescriptionRepository.save(prescription);

        // 4. 处理处方药品
        List<CdrPrescriptionItem> savedItems = new ArrayList<>();
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (CdrPrescriptionSyncDTO.PrescriptionItemSyncDTO itemDTO : request.getItems()) {
                CdrPrescriptionItem item = convertItemToEntity(itemDTO, savedPrescription.getPrescriptionId(),
                        request.getPatientId(), request.getPrescriptionDate());
                savedItems.add(cdrPrescriptionItemRepository.save(item));
            }
        }

        // 5. 计算用药提醒
        List<MedicationReminderDTO> reminders = new ArrayList<>();
        if (Boolean.TRUE.equals(request.getCalculateReminder())) {
            reminders = calculateMedicationReminders(request.getPatientId(), savedPrescription.getPrescriptionId());
        }

        // 6. 检测药物相互作用
        List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> alerts = new ArrayList<>();
        if (Boolean.TRUE.equals(request.getCheckInteraction())) {
            alerts = checkDrugInteractions(request.getPatientId(), request.getItems());
        }

        log.info("处方同步成功: prescriptionId={}, itemCount={}",
                savedPrescription.getPrescriptionId(), savedItems.size());

        return buildSyncResult(savedPrescription, savedItems, reminders, alerts);
    }

    @Override
    @Transactional
    public BatchPrescriptionSyncResult batchSyncPrescription(List<CdrPrescriptionSyncDTO> requests) {
        log.info("开始批量同步处方记录: totalCount={}", requests.size());

        int successCount = 0;
        int failureCount = 0;
        List<String> errorMessages = new ArrayList<>();

        for (CdrPrescriptionSyncDTO request : requests) {
            try {
                syncPrescription(request);
                successCount++;
            } catch (Exception e) {
                failureCount++;
                String errorMsg = String.format("同步失败[prescriptionId=%s, patientId=%s]: %s",
                        request.getPrescriptionId(), request.getPatientId(), e.getMessage());
                errorMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }

        log.info("批量处方同步完成: totalCount={}, successCount={}, failureCount={}",
                requests.size(), successCount, failureCount);

        return new BatchPrescriptionSyncResult(requests.size(), successCount, failureCount, errorMessages);
    }

    @Override
    public List<CdrPrescriptionResponseDTO> getPatientPrescriptionHistory(String patientId,
                                                                          LocalDate startDate,
                                                                          LocalDate endDate) {
        log.info("查询患者处方历史: patientId={}, startDate={}, endDate={}", patientId, startDate, endDate);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        List<CdrPrescription> prescriptions;
        if (startDate != null && endDate != null) {
            prescriptions = cdrPrescriptionRepository.findByPatientIdAndPrescriptionDateBetween(
                    patientId, startDate, endDate);
        } else {
            prescriptions = cdrPrescriptionRepository.findByPatientIdOrderByPrescriptionDateDesc(patientId);
        }

        return prescriptions.stream()
                .map(this::buildPrescriptionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CdrPrescriptionResponseDTO getPrescriptionDetail(String prescriptionId) {
        log.info("查询处方详情: prescriptionId={}", prescriptionId);

        CdrPrescription prescription = cdrPrescriptionRepository.findByPrescriptionId(prescriptionId)
                .orElseThrow(() -> new BusinessException("处方不存在: " + prescriptionId));

        List<CdrPrescriptionItem> items = cdrPrescriptionItemRepository
                .findByPrescriptionIdAndDeletedFalse(prescriptionId);

        return buildPrescriptionResponse(prescription, items);
    }

    @Override
    public List<CdrPrescriptionResponseDTO> getCurrentPrescriptions(String patientId) {
        log.info("查询患者当前有效处方: patientId={}", patientId);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        // 查询已发药的处方
        List<CdrPrescription> prescriptions = cdrPrescriptionRepository
                .findByPatientIdAndStatus(patientId, "DISPENSED");

        LocalDate currentDate = LocalDate.now();
        List<CdrPrescriptionResponseDTO> result = new ArrayList<>();

        for (CdrPrescription prescription : prescriptions) {
            List<CdrPrescriptionItem> items = cdrPrescriptionItemRepository.findByPrescriptionIdAndDeletedFalse(
                    prescription.getPrescriptionId());

            // 检查是否有未过期的药品
            boolean hasValidItems = items.stream()
                    .anyMatch(item -> item.getEndDate() == null || !item.getEndDate().isBefore(currentDate));

            if (hasValidItems) {
                result.add(buildPrescriptionResponse(prescription, items));
            }
        }

        return result;
    }

    @Override
    public MedicationListDTO getPatientMedicationList(String patientId) {
        log.info("查询患者用药清单: patientId={}", patientId);

        // 验证患者是否存在
        CdrPatientMaster patient = cdrPatientMasterRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));

        LocalDate currentDate = LocalDate.now();
        List<CdrPrescriptionItem> items = cdrPrescriptionItemRepository.findCurrentMedications(patientId, currentDate);

        // 转换为当前用药DTO
        List<MedicationListDTO.CurrentMedicationDTO> currentMedications = items.stream()
                .map(item -> {
                    CdrPrescription prescription = cdrPrescriptionRepository
                            .findByPrescriptionId(item.getPrescriptionId()).orElse(null);

                    LocalDate endDate = item.getEndDate();
                    if (endDate == null && item.getDurationDays() != null) {
                        endDate = item.getStartDate() != null ? item.getStartDate() : item.getPrescriptionDate();
                        endDate = endDate.plusDays(item.getDurationDays());
                    }

                    Integer remainingDays = null;
                    if (endDate != null) {
                        remainingDays = (int) java.time.temporal.ChronoUnit.DAYS.between(currentDate, endDate);
                        if (remainingDays < 0) {
                            remainingDays = 0;
                        }
                    }

                    return MedicationListDTO.CurrentMedicationDTO.builder()
                            .prescriptionId(item.getPrescriptionId())
                            .itemId(item.getItemId())
                            .drugCode(item.getDrugCode())
                            .drugName(item.getDrugName())
                            .genericName(item.getGenericName())
                            .specification(item.getSpecification())
                            .singleDose(item.getSingleDose())
                            .doseUnit(item.getDoseUnit())
                            .usageInstruction(item.getUsageInstruction())
                            .frequency(item.getFrequency())
                            .frequencyDesc(getFrequencyDesc(item.getFrequency()))
                            .dailyTimes(item.getDailyTimes())
                            .reminderTimes(calculateReminderTimes(item.getDailyTimes(), item.getFrequency()))
                            .prescriptionDate(item.getPrescriptionDate())
                            .startDate(item.getStartDate() != null ? item.getStartDate() : item.getPrescriptionDate())
                            .endDate(endDate)
                            .remainingDays(remainingDays)
                            .isLongTerm(item.getIsLongTerm())
                            .doctorName(prescription != null ? prescription.getDoctorName() : null)
                            .deptName(prescription != null ? prescription.getDeptName() : null)
                            .medicationStatus(calculateMedicationStatus(endDate))
                            .medicationStatusDesc(getMedicationStatusDesc(calculateMedicationStatus(endDate)))
                            .isSpecialDrug(Boolean.TRUE.equals(item.getIsNarcotic()) ||
                                          Boolean.TRUE.equals(item.getIsPsychotropic()))
                            .specialDrugType(getSpecialDrugType(item))
                            .remark(item.getRemark())
                            .build();
                })
                .collect(Collectors.toList());

        // 生成提醒摘要
        List<MedicationListDTO.ReminderSummaryDTO> reminderSummaries = generateReminderSummaries(currentMedications);

        // 统计特殊药品数量
        long specialDrugCount = items.stream()
                .filter(i -> Boolean.TRUE.equals(i.getIsNarcotic()) || Boolean.TRUE.equals(i.getIsPsychotropic()))
                .count();

        long antibioticCount = items.stream()
                .filter(i -> Boolean.TRUE.equals(i.getIsAntibiotic()))
                .count();

        Integer maxDailyTimes = items.stream()
                .map(CdrPrescriptionItem::getDailyTimes)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(null);

        return MedicationListDTO.builder()
                .patientId(patientId)
                .patientName(patient.getPatientName())
                .listDate(currentDate)
                .currentMedications(currentMedications)
                .totalCount(currentMedications.size())
                .maxDailyTimes(maxDailyTimes)
                .specialDrugCount((int) specialDrugCount)
                .antibioticCount((int) antibioticCount)
                .reminderSummaries(reminderSummaries)
                .build();
    }

    @Override
    public List<MedicationReminderDTO> getPatientMedicationReminders(String patientId) {
        log.info("查询患者用药提醒: patientId={}", patientId);

        // 验证患者是否存在
        if (!cdrPatientMasterRepository.existsByPatientId(patientId)) {
            throw new BusinessException("患者不存在: " + patientId);
        }

        LocalDate currentDate = LocalDate.now();
        List<CdrPrescriptionItem> items = cdrPrescriptionItemRepository.findCurrentMedications(patientId, currentDate);

        return items.stream()
                .map(this::buildMedicationReminder)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(MedicationReminderDTO::getStartDate)
                        .thenComparing(r -> r.getReminderTimes() != null && !r.getReminderTimes().isEmpty()
                                ? r.getReminderTimes().get(0) : ""))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletePrescription(String prescriptionId) {
        log.info("删除处方记录: prescriptionId={}", prescriptionId);

        CdrPrescription prescription = cdrPrescriptionRepository.findByPrescriptionId(prescriptionId)
                .orElseThrow(() -> new BusinessException("处方不存在: " + prescriptionId));

        // 逻辑删除处方药品明细
        cdrPrescriptionItemRepository.softDeleteByPrescriptionId(prescriptionId);

        // 删除处方
        cdrPrescriptionRepository.delete(prescription);

        log.info("处方删除成功: prescriptionId={}", prescriptionId);
    }

    @Override
    public boolean isDuplicatePrescription(String prescriptionId) {
        return cdrPrescriptionRepository.existsByPrescriptionId(prescriptionId);
    }

    @Override
    public List<MedicationReminderDTO> calculateMedicationReminders(String patientId, String prescriptionId) {
        log.info("计算用药提醒: patientId={}, prescriptionId={}", patientId, prescriptionId);

        List<CdrPrescriptionItem> items = cdrPrescriptionItemRepository
                .findByPrescriptionIdAndDeletedFalse(prescriptionId);

        return items.stream()
                .map(this::buildMedicationReminder)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> checkDrugInteractions(
            String patientId, List<CdrPrescriptionSyncDTO.PrescriptionItemSyncDTO> items) {
        log.info("检测药物相互作用: patientId={}, itemCount={}", patientId, items.size());

        List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> alerts = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();

        for (CdrPrescriptionSyncDTO.PrescriptionItemSyncDTO newItem : items) {
            String atcCode = newItem.getAtcCode();
            if (atcCode == null || atcCode.length() < 3) {
                continue;
            }

            // 获取ATC一级分类（前3位）
            String atcFirstLevel = atcCode.substring(0, 3);

            // 检查当前用药中的重复用药
            List<CdrPrescriptionItem> currentItems = cdrPrescriptionItemRepository
                    .findDuplicateMedications(patientId, newItem.getDrugCode(), currentDate);

            if (!currentItems.isEmpty()) {
                alerts.add(CdrPrescriptionResponseDTO.DrugInteractionAlertDTO.builder()
                        .alertId(UUID.randomUUID().toString())
                        .severity("MEDIUM")
                        .severityDesc("中等")
                        .interactionType("DUPPLICATE")
                        .description("检测到重复用药：" + newItem.getDrugName())
                        .involvedDrugs(Arrays.asList(newItem.getDrugName(),
                                currentItems.get(0).getDrugName()))
                        .recommendation("建议确认是否需要同时使用相同或相似的药品，如有疑问请咨询医生或药师")
                        .build());
            }

            // 检查同类药物（相同ATC一级分类）
            List<CdrPrescriptionItem> sameAtcItems = cdrPrescriptionItemRepository
                    .findByAtcCodeAndPatient(patientId, atcFirstLevel, currentDate);

            // 排除自己
            sameAtcItems.removeIf(item -> newItem.getDrugCode().equals(item.getDrugCode()));

            if (!sameAtcItems.isEmpty()) {
                alerts.add(CdrPrescriptionResponseDTO.DrugInteractionAlertDTO.builder()
                        .alertId(UUID.randomUUID().toString())
                        .severity("LOW")
                        .severityDesc("低")
                        .interactionType("INTERACTION")
                        .description("检测到同类药物：" + newItem.getDrugName())
                        .involvedDrugs(Arrays.asList(newItem.getDrugName(),
                                sameAtcItems.get(0).getDrugName()))
                        .recommendation("检测到同类药物，请注意可能的叠加效应")
                        .build());
            }

            // 检查已知药物相互作用
            List<String> interactions = DRUG_INTERACTIONS.get(atcFirstLevel);
            if (interactions != null) {
                for (String interactionAtc : interactions) {
                    List<CdrPrescriptionItem> interactionItems = cdrPrescriptionItemRepository
                            .findByAtcCodeAndPatient(patientId, interactionAtc, currentDate);

                    if (!interactionItems.isEmpty()) {
                        alerts.add(CdrPrescriptionResponseDTO.DrugInteractionAlertDTO.builder()
                                .alertId(UUID.randomUUID().toString())
                                .severity("HIGH")
                                .severityDesc("高")
                                .interactionType("CONTRAINDICATION")
                                .description("检测到药物相互作用：" + newItem.getDrugName() +
                                        " 与 " + interactionItems.get(0).getDrugName())
                                .involvedDrugs(Arrays.asList(newItem.getDrugName(),
                                        interactionItems.get(0).getDrugName()))
                                .recommendation("建议咨询医生或药师，可能需要调整用药方案")
                                .build());
                    }
                }
            }
        }

        return alerts;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 验证患者是否存在
     */
    private CdrPatientMaster validatePatientExists(String patientId) {
        return cdrPatientMasterRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("患者不存在: " + patientId));
    }

    /**
     * 转换为处方实体
     */
    private CdrPrescription convertToEntity(CdrPrescriptionSyncDTO dto) {
        CdrPrescription entity = new CdrPrescription();
        entity.setPrescriptionId(dto.getPrescriptionId());
        entity.setPatientId(dto.getPatientId());
        entity.setVisitId(dto.getVisitId());
        entity.setPrescriptionNo(dto.getPrescriptionNo());
        entity.setPrescriptionDate(dto.getPrescriptionDate());
        entity.setDeptCode(dto.getDeptCode());
        entity.setDoctorCode(dto.getDoctorCode());
        entity.setDoctorName(dto.getDoctorName());
        entity.setDrugCount(dto.getItems() != null ? dto.getItems().size() : 0);
        entity.setTotalFee(dto.getTotalFee());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : "DISPENSED");
        return entity;
    }

    /**
     * 转换为处方药品实体
     */
    private CdrPrescriptionItem convertItemToEntity(CdrPrescriptionSyncDTO.PrescriptionItemSyncDTO dto,
                                                     String prescriptionId, String patientId, LocalDate prescriptionDate) {
        CdrPrescriptionItem entity = new CdrPrescriptionItem();
        entity.setItemId(generateItemId());
        entity.setPrescriptionId(prescriptionId);
        entity.setPatientId(patientId);
        entity.setDrugCode(dto.getDrugCode());
        entity.setDrugName(dto.getDrugName());
        entity.setGenericName(dto.getGenericName());
        entity.setSpecification(dto.getSpecification());
        entity.setDosageForm(dto.getDosageForm());
        entity.setSingleDose(dto.getSingleDose());
        entity.setDoseUnit(dto.getDoseUnit());
        entity.setUsage(dto.getUsage());
        entity.setUsageInstruction(dto.getUsageInstruction());
        entity.setFrequency(dto.getFrequency());
        entity.setFrequencyCode(dto.getFrequencyCode());
        entity.setDailyTimes(dto.getDailyTimes());
        entity.setDurationDays(dto.getDurationDays());
        entity.setQuantity(dto.getQuantity());
        entity.setQuantityUnit(dto.getQuantityUnit());
        entity.setUnitPrice(dto.getUnitPrice());
        entity.setAmount(dto.getAmount());
        entity.setDrugCategory(dto.getDrugCategory());
        entity.setIsExpensive(dto.getIsExpensive());
        entity.setIsNarcotic(dto.getIsNarcotic());
        entity.setIsPsychotropic(dto.getIsPsychotropic());
        entity.setIsAntibiotic(dto.getIsAntibiotic());
        entity.setDispensedQuantity(dto.getDispensedQuantity());
        entity.setDispensedTime(dto.getDispensedTime());
        entity.setRemark(dto.getRemark());
        entity.setAtcCode(dto.getAtcCode());
        entity.setPrescriptionDate(prescriptionDate);

        // 计算开始日期和结束日期
        entity.setStartDate(prescriptionDate);
        if (dto.getDurationDays() != null && dto.getDurationDays() > 0) {
            entity.setEndDate(prescriptionDate.plusDays(dto.getDurationDays()));
        }

        // 判断是否长期用药（超过30天）
        entity.setIsLongTerm(dto.getDurationDays() != null && dto.getDurationDays() > 30);

        return entity;
    }

    /**
     * 构建处方响应
     */
    private CdrPrescriptionResponseDTO buildPrescriptionResponse(CdrPrescription prescription) {
        List<CdrPrescriptionItem> items = cdrPrescriptionItemRepository
                .findByPrescriptionIdAndDeletedFalse(prescription.getPrescriptionId());
        return buildPrescriptionResponse(prescription, items);
    }

    /**
     * 构建处方响应（带药品列表）
     */
    private CdrPrescriptionResponseDTO buildPrescriptionResponse(CdrPrescription prescription,
                                                                 List<CdrPrescriptionItem> items) {
        List<CdrPrescriptionResponseDTO.PrescriptionItemDTO> itemDTOs = items.stream()
                .map(this::buildItemResponse)
                .collect(Collectors.toList());

        return CdrPrescriptionResponseDTO.builder()
                .id(prescription.getId())
                .prescriptionId(prescription.getPrescriptionId())
                .patientId(prescription.getPatientId())
                .visitId(prescription.getVisitId())
                .prescriptionNo(prescription.getPrescriptionNo())
                .prescriptionDate(prescription.getPrescriptionDate())
                .deptCode(prescription.getDeptCode())
                .doctorCode(prescription.getDoctorCode())
                .doctorName(prescription.getDoctorName())
                .prescriptionType(prescription.getPrescriptionType())
                .prescriptionTypeDesc(getPrescriptionTypeDesc(prescription.getPrescriptionType()))
                .status(prescription.getStatus())
                .statusDesc(getStatusDesc(prescription.getStatus()))
                .drugCount(prescription.getDrugCount())
                .totalFee(prescription.getTotalFee())
                .items(itemDTOs)
                .createdAt(prescription.getCreatedAt())
                .updatedAt(prescription.getUpdatedAt())
                .build();
    }

    /**
     * 构建药品项响应
     */
    private CdrPrescriptionResponseDTO.PrescriptionItemDTO buildItemResponse(CdrPrescriptionItem item) {
        return CdrPrescriptionResponseDTO.PrescriptionItemDTO.builder()
                .id(item.getId())
                .itemId(item.getItemId())
                .prescriptionId(item.getPrescriptionId())
                .drugCode(item.getDrugCode())
                .drugName(item.getDrugName())
                .genericName(item.getGenericName())
                .specification(item.getSpecification())
                .dosageForm(item.getDosageForm())
                .dosageFormDesc(getDosageFormDesc(item.getDosageForm()))
                .singleDose(item.getSingleDose())
                .doseUnit(item.getDoseUnit())
                .usage(item.getUsage())
                .usageDesc(getUsageDesc(item.getUsage()))
                .usageInstruction(item.getUsageInstruction())
                .frequency(item.getFrequency())
                .frequencyDesc(getFrequencyDesc(item.getFrequency()))
                .dailyTimes(item.getDailyTimes())
                .durationDays(item.getDurationDays())
                .quantity(item.getQuantity())
                .quantityUnit(item.getQuantityUnit())
                .unitPrice(item.getUnitPrice())
                .amount(item.getAmount())
                .drugCategory(item.getDrugCategory())
                .isExpensive(item.getIsExpensive())
                .isNarcotic(item.getIsNarcotic())
                .isPsychotropic(item.getIsPsychotropic())
                .isAntibiotic(item.getIsAntibiotic())
                .dispensedQuantity(item.getDispensedQuantity())
                .dispensedTime(item.getDispensedTime())
                .remark(item.getRemark())
                .atcCode(item.getAtcCode())
                .build();
    }

    /**
     * 构建用药提醒
     */
    private MedicationReminderDTO buildMedicationReminder(CdrPrescriptionItem item) {
        if (item.getDailyTimes() == null || item.getDailyTimes() <= 0) {
            return null;
        }

        LocalDate currentDate = LocalDate.now();
        LocalDate endDate = item.getEndDate();

        // 如果已过期，返回null
        if (endDate != null && endDate.isBefore(currentDate)) {
            return null;
        }

        List<String> reminderTimes = calculateReminderTimes(item.getDailyTimes(), item.getFrequency());

        Integer remainingDays = null;
        if (endDate != null) {
            remainingDays = (int) java.time.temporal.ChronoUnit.DAYS.between(currentDate, endDate);
            if (remainingDays < 0) {
                remainingDays = 0;
            }
        }

        String messageTemplate = String.format("【用药提醒】%s %s，%s，%s",
                item.getDrugName(),
                item.getSpecification() != null ? item.getSpecification() : "",
                item.getSingleDose() != null && item.getDoseUnit() != null
                        ? item.getSingleDose() + item.getDoseUnit() : "",
                getFrequencyDesc(item.getFrequency()));

        return MedicationReminderDTO.builder()
                .reminderId(UUID.randomUUID().toString())
                .prescriptionId(item.getPrescriptionId())
                .itemId(item.getItemId())
                .drugCode(item.getDrugCode())
                .drugName(item.getDrugName())
                .specification(item.getSpecification())
                .singleDose(item.getSingleDose())
                .doseUnit(item.getDoseUnit())
                .usageInstruction(item.getUsageInstruction())
                .reminderType(item.getIsLongTerm() ? "LONG_TERM" : "DAILY")
                .reminderTypeDesc(item.getIsLongTerm() ? "长期用药" : "短期用药")
                .reminderTimes(reminderTimes)
                .frequencyDescription(getFrequencyDesc(item.getFrequency()))
                .startDate(item.getStartDate() != null ? item.getStartDate() : item.getPrescriptionDate())
                .endDate(endDate)
                .totalDays(item.getDurationDays())
                .remainingDays(remainingDays)
                .isLongTerm(item.getIsLongTerm())
                .enabled(Boolean.TRUE)
                .messageTemplate(messageTemplate)
                .specialInstruction(item.getRemark())
                .prescriptionDate(item.getPrescriptionDate())
                .createdAt(item.getCreatedAt() != null ? item.getCreatedAt().toString() : null)
                .build();
    }

    /**
     * 构建同步结果
     */
    private PrescriptionSyncResult buildSyncResult(CdrPrescription prescription,
                                                   List<CdrPrescriptionItem> items,
                                                   List<MedicationReminderDTO> reminders,
                                                   List<CdrPrescriptionResponseDTO.DrugInteractionAlertDTO> alerts) {
        CdrPrescriptionResponseDTO responseDTO = buildPrescriptionResponse(prescription, items);
        return new PrescriptionSyncResult(responseDTO, reminders, alerts, items.size());
    }

    /**
     * 计算提醒时间
     */
    private List<String> calculateReminderTimes(Integer dailyTimes, String frequency) {
        List<String> times = new ArrayList<>();

        if (dailyTimes == null || dailyTimes <= 0) {
            return times;
        }

        // 根据每日次数计算提醒时间
        switch (dailyTimes) {
            case 1:
                times.add("08:00");
                break;
            case 2:
                times.add("08:00");
                times.add("20:00");
                break;
            case 3:
                times.add("08:00");
                times.add("14:00");
                times.add("20:00");
                break;
            case 4:
                times.add("08:00");
                times.add("12:00");
                times.add("18:00");
                times.add("22:00");
                break;
            default:
                // 更多次数平均分配
                for (int i = 0; i < dailyTimes; i++) {
                    int hour = 8 + (16 * i / dailyTimes);
                    times.add(String.format("%02d:00", hour));
                }
        }

        return times;
    }

    /**
     * 生成提醒摘要
     */
    private List<MedicationListDTO.ReminderSummaryDTO> generateReminderSummaries(
            List<MedicationListDTO.CurrentMedicationDTO> medications) {

        Map<String, List<String>> timeToMedications = new HashMap<>();

        for (MedicationListDTO.CurrentMedicationDTO med : medications) {
            if (med.getReminderTimes() != null) {
                for (String time : med.getReminderTimes()) {
                    timeToMedications.computeIfAbsent(time, k -> new ArrayList<>()).add(med.getDrugName());
                }
            }
        }

        return timeToMedications.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> MedicationListDTO.ReminderSummaryDTO.builder()
                        .reminderTime(entry.getKey())
                        .medicationCount(entry.getValue().size())
                        .medicationNames(entry.getValue())
                        .reminderMessage(String.format("【%s】需要服用%d种药品：%s",
                                entry.getKey(), entry.getValue().size(),
                                String.join("、", entry.getValue())))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 计算用药状态
     */
    private String calculateMedicationStatus(LocalDate endDate) {
        if (endDate == null) {
            return "ACTIVE";
        }

        LocalDate currentDate = LocalDate.now();
        if (endDate.isBefore(currentDate)) {
            return "EXPIRED";
        } else if (endDate.equals(currentDate)) {
            return "COMPLETED";
        } else {
            return "ACTIVE";
        }
    }

    /**
     * 获取特殊药品类型
     */
    private String getSpecialDrugType(CdrPrescriptionItem item) {
        if (Boolean.TRUE.equals(item.getIsNarcotic())) {
            return "麻醉药品";
        } else if (Boolean.TRUE.equals(item.getIsPsychotropic())) {
            return "精神药品";
        } else if (Boolean.TRUE.equals(item.getIsExpensive())) {
            return "贵重药品";
        }
        return null;
    }

    /**
     * 生成明细ID
     */
    private String generateItemId() {
        return "RX-ITEM-" + LocalDateTime.now().format(ID_DATE_FORMATTER) + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    // ==================== 描述方法 ====================

    private String getPrescriptionTypeDesc(String type) {
        if (type == null) {
            return "门诊";
        }
        return switch (type) {
            case "OUTPATIENT" -> "门诊";
            case "INPATIENT" -> "住院";
            case "EMERGENCY" -> "急诊";
            default -> type;
        };
    }

    private String getStatusDesc(String status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case "DRAFT" -> "草稿";
            case "PENDING" -> "待审核";
            case "DISPENSING" -> "发药中";
            case "DISPENSED" -> "已发药";
            case "CANCELLED" -> "已取消";
            default -> "未知";
        };
    }

    private String getDosageFormDesc(String form) {
        if (form == null) {
            return null;
        }
        return switch (form) {
            case "TABLET" -> "片剂";
            case "CAPSULE" -> "胶囊";
            case "INJECTION" -> "注射剂";
            case "SYRUP" -> "糖浆";
            case "SOLUTION" -> "溶液";
            case "POWDER" -> "粉剂";
            case "OINTMENT" -> "软膏";
            case "DROP" -> "滴剂";
            default -> form;
        };
    }

    private String getUsageDesc(String usage) {
        if (usage == null) {
            return null;
        }
        return switch (usage) {
            case "ORAL" -> "口服";
            case "INJECTION" -> "注射";
            case "EXTERNAL" -> "外用";
            case "INHALATION" -> "吸入";
            case "INTRAVENOUS" -> "静脉滴注";
            case "INTRAMUSCULAR" -> "肌肉注射";
            default -> usage;
        };
    }

    private String getFrequencyDesc(String frequency) {
        if (frequency == null) {
            return null;
        }
        return switch (frequency) {
            case "QD" -> "每日一次";
            case "BID" -> "每日两次";
            case "TID" -> "每日三次";
            case "QID" -> "每日四次";
            case "QOD" -> "隔日一次";
            case "QW" -> "每周一次";
            case "QH" -> "每小时一次";
            case "PRN" -> "必要时";
            case "STAT" -> "立即";
            default -> frequency;
        };
    }

    private String getMedicationStatusDesc(String status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case "ACTIVE" -> "使用中";
            case "EXPIRED" -> "已过期";
            case "COMPLETED" -> "已完成";
            case "PAUSED" -> "已暂停";
            default -> "未知";
        };
    }
}
