package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.CreateAssessmentRequest;
import com.health.usercenter.management.entity.SpecialDiseaseAssessment;
import com.health.usercenter.management.entity.SpecialDiseaseRecord;
import com.health.usercenter.management.entity.SpecialDiseaseType;
import com.health.usercenter.management.repository.SpecialDiseaseAssessmentRepository;
import com.health.usercenter.management.repository.SpecialDiseaseRecordRepository;
import com.health.usercenter.management.repository.SpecialDiseaseTypeRepository;
import com.health.usercenter.management.service.SpecialDiseaseAssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 专病评估服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpecialDiseaseAssessmentServiceImpl implements SpecialDiseaseAssessmentService {

    private final SpecialDiseaseAssessmentRepository assessmentRepository;
    private final SpecialDiseaseRecordRepository recordRepository;
    private final SpecialDiseaseTypeRepository typeRepository;

    @Override
    @Transactional
    public SpecialDiseaseAssessment create(Long recordId, CreateAssessmentRequest request) {
        // 获取专病档案
        SpecialDiseaseRecord record = recordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("专病档案不存在: " + recordId));

        SpecialDiseaseAssessment assessment = new SpecialDiseaseAssessment();
        assessment.setRecordId(recordId);
        assessment.setPatientId(record.getPatientId());
        assessment.setDiseaseTypeId(record.getDiseaseTypeId());
        assessment.setAssessmentType(request.getAssessmentType() != null ? request.getAssessmentType() : "follow_up");
        assessment.setAssessmentDate(request.getAssessmentDate() != null ? request.getAssessmentDate() : LocalDate.now());
        assessment.setAssessorId(request.getAssessorId());
        assessment.setAssessorName(request.getAssessorName());
        assessment.setItems(request.getItems());
        assessment.setTotalScore(request.getTotalScore());
        assessment.setRiskLevel(request.getRiskLevel());
        assessment.setRecommendations(request.getRecommendations());
        assessment.setNotes(request.getNotes());

        assessment = assessmentRepository.save(assessment);

        // 更新专病档案的评估信息
        record.setLastAssessmentDate(assessment.getAssessmentDate());
        if (assessment.getTotalScore() != null) {
            record.setAssessmentScore(assessment.getTotalScore());
        }
        if (assessment.getRiskLevel() != null) {
            record.setRiskLevel(assessment.getRiskLevel());
        }
        recordRepository.save(record);

        log.info("创建专病评估记录成功: id={}, recordId={}", assessment.getId(), recordId);
        return assessment;
    }

    @Override
    public SpecialDiseaseAssessment getById(Long id) {
        return assessmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("评估记录不存在: " + id));
    }

    @Override
    public List<SpecialDiseaseAssessment> getByRecordId(Long recordId) {
        return assessmentRepository.findByRecordIdOrderByAssessmentDateDesc(recordId);
    }

    @Override
    public Page<SpecialDiseaseAssessment> getByRecordId(Long recordId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "assessmentDate"));
        return assessmentRepository.findByRecordIdOrderByAssessmentDateDesc(recordId, pageable);
    }

    @Override
    public List<SpecialDiseaseAssessment> getByPatientId(Long patientId) {
        return assessmentRepository.findByPatientIdOrderByAssessmentDateDesc(patientId);
    }

    @Override
    public SpecialDiseaseAssessment getLatestByRecordId(Long recordId) {
        return assessmentRepository.findFirstByRecordIdOrderByAssessmentDateDesc(recordId)
            .orElse(null);
    }

    @Override
    public List<SpecialDiseaseAssessment> getByDateRange(LocalDate start, LocalDate end) {
        return assessmentRepository.findByAssessmentDateBetween(start, end);
    }

    @Override
    public String getAssessmentTemplate(Long diseaseTypeId) {
        SpecialDiseaseType type = typeRepository.findById(diseaseTypeId)
            .orElseThrow(() -> new RuntimeException("专病类型不存在: " + diseaseTypeId));
        return type.getAssessmentTemplate();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SpecialDiseaseAssessment assessment = getById(id);
        assessmentRepository.delete(assessment);
        log.info("删除评估记录成功: id={}", id);
    }
}
