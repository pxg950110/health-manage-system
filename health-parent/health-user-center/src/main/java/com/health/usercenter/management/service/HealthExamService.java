package com.health.usercenter.management.service;

import com.health.usercenter.management.dto.HealthExamDetailDTO;
import com.health.usercenter.management.dto.HealthExamListDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface HealthExamService {
    
    /**
     * 分页查询体检列表
     */
    Page<HealthExamListDTO> getExamList(Long patientId, String empi, String examType, 
                                         LocalDate startDate, LocalDate endDate, 
                                         Pageable pageable);
    
    /**
     * 获取体检详情
     */
    HealthExamDetailDTO getExamDetail(Long examId);
    
    /**
     * 获取患者最新体检
     */
    HealthExamDetailDTO getLatestExam(Long patientId);
    
    /**
     * 获取体检异常项统计
     */
    ExamStatistics getExamStatistics(Long patientId);
    
    /**
     * 体检统计信息
     */
    record ExamStatistics(
        Long totalExams,
        String latestExamDate,
        Double avgScore,
        Long totalAbnormalItems
    ) {}
}

