package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.HealthExamDetailDTO;
import com.health.usercenter.management.dto.HealthExamListDTO;
import com.health.usercenter.management.entity.HealthExam;
import com.health.usercenter.management.entity.HealthExamExamResult;
import com.health.usercenter.management.entity.HealthExamLabResult;
import com.health.usercenter.management.repository.HealthExamExamResultRepository;
import com.health.usercenter.management.repository.HealthExamLabResultRepository;
import com.health.usercenter.management.repository.HealthExamRepository;
import com.health.usercenter.management.service.HealthExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthExamServiceImpl implements HealthExamService {
    
    private final HealthExamRepository examRepository;
    private final HealthExamLabResultRepository labResultRepository;
    private final HealthExamExamResultRepository examResultRepository;
    
    @Override
    public Page<HealthExamListDTO> getExamList(Long patientId, String empi, String examType,
                                                LocalDate startDate, LocalDate endDate,
                                                Pageable pageable) {
        Page<HealthExam> exams = examRepository.findByConditions(
            patientId, empi, examType, startDate, endDate, pageable
        );
        
        List<HealthExamListDTO> dtoList = exams.getContent().stream()
            .map(this::convertToListDTO)
            .collect(Collectors.toList());
        
        return new PageImpl<>(dtoList, pageable, exams.getTotalElements());
    }
    
    @Override
    @Transactional(readOnly = true)
    public HealthExamDetailDTO getExamDetail(Long examId) {
        HealthExam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("体检记录不存在: " + examId));
        
        return convertToDetailDTO(exam);
    }
    
    @Override
    @Transactional(readOnly = true)
    public HealthExamDetailDTO getLatestExam(Long patientId) {
        Optional<HealthExam> latestExam = examRepository.findLatestByPatientId(patientId);
        return latestExam.map(this::convertToDetailDTO).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExamStatistics getExamStatistics(Long patientId) {
        Long totalExams = examRepository.countByPatientId(patientId);
        
        Optional<HealthExam> latestExam = examRepository.findLatestByPatientId(patientId);
        String latestExamDate = latestExam
            .map(e -> e.getExamDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
            .orElse(null);
        
        Double avgScore = examRepository.findByPatientIdOrderByExamDateDesc(patientId).stream()
            .filter(e -> e.getTotalScore() != null)
            .mapToDouble(e -> e.getTotalScore().doubleValue())
            .average()
            .orElse(0.0);
        
        // 统计异常项总数
        Long totalAbnormalItems = examRepository.findByPatientIdOrderByExamDateDesc(patientId).stream()
            .mapToLong(e -> {
                Long labCount = labResultRepository.countAbnormalByExamId(e.getId());
                Long examCount = examResultRepository.countAbnormalByExamId(e.getId());
                return labCount + examCount;
            })
            .sum();
        
        return new ExamStatistics(totalExams, latestExamDate, avgScore, totalAbnormalItems);
    }
    
    private HealthExamListDTO convertToListDTO(HealthExam exam) {
        HealthExamListDTO dto = new HealthExamListDTO();
        dto.setId(exam.getId());
        dto.setExamNo(exam.getExamNo());
        dto.setPatientId(exam.getPatientId());
        dto.setEmpi(exam.getEmpi());
        dto.setExamType(exam.getExamType());
        dto.setExamDate(exam.getExamDate() != null ? 
            exam.getExamDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : null);
        dto.setExamOrg(exam.getExamOrg());
        dto.setStatus(exam.getStatus());
        dto.setTotalScore(exam.getTotalScore());
        
        // 计算异常项数
        Long labAbnormal = labResultRepository.countAbnormalByExamId(exam.getId());
        Long examAbnormal = examResultRepository.countAbnormalByExamId(exam.getId());
        dto.setAbnormalCount((int) ((labAbnormal != null ? labAbnormal : 0) + (examAbnormal != null ? examAbnormal : 0)));
        
        return dto;
    }
    
    private HealthExamDetailDTO convertToDetailDTO(HealthExam exam) {
        HealthExamDetailDTO dto = new HealthExamDetailDTO();
        dto.setId(exam.getId());
        dto.setExamNo(exam.getExamNo());
        dto.setPatientId(exam.getPatientId());
        dto.setEmpi(exam.getEmpi());
        dto.setExamType(exam.getExamType());
        dto.setExamDate(exam.getExamDate() != null ? 
            exam.getExamDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : null);
        dto.setExamOrg(exam.getExamOrg());
        dto.setExaminer(exam.getExaminer());
        dto.setStatus(exam.getStatus());
        dto.setTotalScore(exam.getTotalScore());
        dto.setHealthAssessment(exam.getHealthAssessment());
        dto.setSuggestions(exam.getSuggestions());
        
        // 获取检验结果
        List<HealthExamLabResult> labResults = labResultRepository.findByExamId(exam.getId());
        List<HealthExamDetailDTO.LabResultDTO> labDTOs = labResults.stream()
            .map(this::convertToLabResultDTO)
            .collect(Collectors.toList());
        dto.setLabResults(labDTOs);

        // 获取检查结果
        List<HealthExamExamResult> examResults = examResultRepository.findByExamId(exam.getId());
        List<HealthExamDetailDTO.ExamResultDTO> examDTOs = examResults.stream()
            .map(this::convertToExamResultDTO)
            .collect(Collectors.toList());
        dto.setExamResults(examDTOs);
        
        // 计算异常项数
        Long labAbnormal = labResultRepository.countAbnormalByExamId(exam.getId());
        Long examAbnormal = examResultRepository.countAbnormalByExamId(exam.getId());
        dto.setAbnormalCount((int) ((labAbnormal != null ? labAbnormal : 0) + (examAbnormal != null ? examAbnormal : 0)));
        
        return dto;
    }
    
    private HealthExamDetailDTO.LabResultDTO convertToLabResultDTO(HealthExamLabResult result) {
        HealthExamDetailDTO.LabResultDTO dto = new HealthExamDetailDTO.LabResultDTO();
        dto.setId(result.getId());
        dto.setLabCategory(result.getLabCategory());
        dto.setLabItemName(result.getLabItemName());
        dto.setLabItemCode(result.getLabItemCode());
        dto.setResultValue(result.getResult());
        dto.setResultUnit(result.getResultUnit());
        dto.setReferenceMin(result.getRefRangeLow());
        dto.setReferenceMax(result.getRefRangeHigh());

        // 构建参考范围字符串
        if (result.getRefRangeLow() != null && result.getRefRangeHigh() != null) {
            dto.setReferenceRange(result.getRefRangeLow() + "-" + result.getRefRangeHigh());
        }

        dto.setIsAbnormal(result.getIsAbnormal());
        dto.setAbnormalFlag(result.getAbnormalFlag());

        return dto;
    }

    private HealthExamDetailDTO.ExamResultDTO convertToExamResultDTO(HealthExamExamResult result) {
        HealthExamDetailDTO.ExamResultDTO dto = new HealthExamDetailDTO.ExamResultDTO();
        dto.setId(result.getId());
        dto.setExamCategory(result.getExamCategory());
        dto.setExamItemName(result.getExamItemName());
        dto.setExamItemCode(result.getExamItemCode());
        dto.setResultValue(result.getResult());
        dto.setIsAbnormal(result.getIsAbnormal());
        dto.setExaminerComment(result.getDescription());

        return dto;
    }
}

