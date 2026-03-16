package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.CreateVisitRequest;
import com.health.usercenter.management.dto.VisitDTO;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.entity.Visit;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.repository.VisitRepository;
import com.health.usercenter.management.service.VisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitServiceImpl implements VisitService {

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;

    // 用于生成就诊号的计数器
    private final AtomicInteger visitNoCounter = new AtomicInteger(1);

    @Override
    public List<VisitDTO> getVisitsByPatientId(Long patientId) {
        // 验证患者是否存在
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));

        List<Visit> visits = visitRepository.findByPatientIdOrderByVisitDateDesc(patientId);
        return visits.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public VisitDTO getCurrentVisit(Long patientId) {
        // 验证患者是否存在
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));

        Visit visit = visitRepository.findFirstByPatientIdOrderByVisitDateDesc(patientId);
        if (visit == null) {
            throw new RuntimeException("患者没有就诊记录: " + patientId);
        }
        return convertToDTO(visit);
    }

    @Override
    @Transactional
    public VisitDTO createVisit(CreateVisitRequest request) {
        // 验证患者是否存在
        Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(() -> new RuntimeException("患者不存在: " + request.getPatientId()));

        Visit visit = new Visit();
        visit.setPatientId(request.getPatientId());
        visit.setVisitNo(generateVisitNo());
        visit.setVisitType(request.getVisitType());
        visit.setVisitDate(request.getVisitDate());
        visit.setDischargeDate(request.getDischargeDate());
        visit.setDepartmentId(request.getDepartmentId());
        visit.setDepartmentName(request.getDepartmentName());
        visit.setDoctorId(request.getDoctorId());
        visit.setDoctorName(request.getDoctorName());
        visit.setNurseId(request.getNurseId());
        visit.setNurseName(request.getNurseName());
        visit.setStatus(request.getStatus() != null ? request.getStatus() : "active");
        visit.setRiskLevel(request.getRiskLevel() != null ? request.getRiskLevel() : "low");
        visit.setDiagnosis(request.getDiagnosis());
        visit.setChiefComplaint(request.getChiefComplaint());
        visit.setNotes(request.getNotes());

        visit = visitRepository.save(visit);
        log.info("创建就诊记录成功: visitNo={}, patientId={}", visit.getVisitNo(), visit.getPatientId());

        return convertToDTO(visit);
    }

    @Override
    @Transactional
    public VisitDTO updateVisit(Long id, CreateVisitRequest request) {
        Visit visit = visitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("就诊记录不存在: " + id));

        // 如果修改了患者ID，验证新患者是否存在
        if (request.getPatientId() != null && !request.getPatientId().equals(visit.getPatientId())) {
            Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("患者不存在: " + request.getPatientId()));
            visit.setPatientId(request.getPatientId());
        }

        visit.setVisitType(request.getVisitType());
        visit.setVisitDate(request.getVisitDate());
        visit.setDischargeDate(request.getDischargeDate());
        visit.setDepartmentId(request.getDepartmentId());
        visit.setDepartmentName(request.getDepartmentName());
        visit.setDoctorId(request.getDoctorId());
        visit.setDoctorName(request.getDoctorName());
        visit.setNurseId(request.getNurseId());
        visit.setNurseName(request.getNurseName());
        visit.setRiskLevel(request.getRiskLevel());
        visit.setDiagnosis(request.getDiagnosis());
        visit.setChiefComplaint(request.getChiefComplaint());
        visit.setNotes(request.getNotes());

        visit = visitRepository.save(visit);
        log.info("更新就诊记录成功: visitNo={}", visit.getVisitNo());

        return convertToDTO(visit);
    }

    @Override
    @Transactional
    public void deleteVisit(Long id) {
        Visit visit = visitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("就诊记录不存在: " + id));

        visitRepository.delete(visit);
        log.info("删除就诊记录成功: visitNo={}", visit.getVisitNo());
    }

    @Override
    @Transactional
    public VisitDTO updateVisitStatus(Long id, String status) {
        Visit visit = visitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("就诊记录不存在: " + id));

        // 验证状态是否合法
        if (!isValidStatus(status)) {
            throw new RuntimeException("无效的就诊状态: " + status);
        }

        visit.setStatus(status);
        visit = visitRepository.save(visit);
        log.info("更新就诊状态成功: visitNo={}, status={}", visit.getVisitNo(), status);

        return convertToDTO(visit);
    }

    @Override
    public VisitDTO getVisitById(Long id) {
        Visit visit = visitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("就诊记录不存在: " + id));
        return convertToDTO(visit);
    }

    @Override
    public VisitDTO getVisitByVisitNo(String visitNo) {
        Visit visit = visitRepository.findByVisitNo(visitNo)
            .orElseThrow(() -> new RuntimeException("就诊记录不存在: " + visitNo));
        return convertToDTO(visit);
    }

    @Override
    public String generateVisitNo() {
        // 生成就诊号：V + 年月日 + 4位序号
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int seq = visitNoCounter.getAndIncrement();
        return String.format("V%s%04d", dateStr, seq);
    }

    /**
     * 验证状态是否合法
     */
    private boolean isValidStatus(String status) {
        return status.equals("active") || status.equals("hospitalized") ||
               status.equals("discharged") || status.equals("archived");
    }

    /**
     * 转换为DTO
     */
    private VisitDTO convertToDTO(Visit visit) {
        VisitDTO dto = new VisitDTO();
        dto.setId(visit.getId());
        dto.setPatientId(visit.getPatientId());

        // 从患者表获取患者信息
        if (visit.getPatientId() != null) {
            patientRepository.findById(visit.getPatientId()).ifPresent(patient -> {
                dto.setPatientNo(patient.getPatientNo());
                dto.setPatientName(patient.getName());
            });
        }

        dto.setVisitNo(visit.getVisitNo());
        dto.setVisitType(visit.getVisitType());
        dto.setVisitTypeLabel(getVisitTypeLabel(visit.getVisitType()));
        dto.setVisitDate(visit.getVisitDate());
        dto.setDischargeDate(visit.getDischargeDate());
        dto.setDepartmentId(visit.getDepartmentId());
        dto.setDepartmentName(visit.getDepartmentName());
        dto.setDoctorId(visit.getDoctorId());
        dto.setDoctorName(visit.getDoctorName());
        dto.setNurseId(visit.getNurseId());
        dto.setNurseName(visit.getNurseName());
        dto.setStatus(visit.getStatus());
        dto.setStatusLabel(getStatusLabel(visit.getStatus()));
        dto.setRiskLevel(visit.getRiskLevel());
        dto.setRiskLevelLabel(getRiskLevelLabel(visit.getRiskLevel()));
        dto.setDiagnosis(visit.getDiagnosis());
        dto.setChiefComplaint(visit.getChiefComplaint());
        dto.setNotes(visit.getNotes());
        dto.setCreatedAt(visit.getCreatedAt());
        dto.setUpdatedAt(visit.getUpdatedAt());

        return dto;
    }

    /**
     * 获取就诊类型标签
     */
    private String getVisitTypeLabel(String visitType) {
        if (visitType == null) return null;
        return switch (visitType) {
            case "outpatient" -> "门诊";
            case "inpatient" -> "住院";
            default -> visitType;
        };
    }

    /**
     * 获取状态标签
     */
    private String getStatusLabel(String status) {
        if (status == null) return null;
        return switch (status) {
            case "active" -> "进行中";
            case "hospitalized" -> "住院中";
            case "discharged" -> "已出院";
            case "archived" -> "已归档";
            default -> status;
        };
    }

    /**
     * 获取风险等级标签
     */
    private String getRiskLevelLabel(String riskLevel) {
        if (riskLevel == null) return null;
        return switch (riskLevel) {
            case "low" -> "低风险";
            case "medium" -> "中风险";
            case "high" -> "高风险";
            case "critical" -> "危急";
            default -> riskLevel;
        };
    }
}
