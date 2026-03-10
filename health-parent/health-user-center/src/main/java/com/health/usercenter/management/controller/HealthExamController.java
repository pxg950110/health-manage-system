package com.health.usercenter.management.controller;

import com.health.usercenter.management.dto.HealthExamDetailDTO;
import com.health.usercenter.management.dto.HealthExamListDTO;
import com.health.usercenter.management.service.HealthExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 体检管理Controller
 */
@RestController
@RequestMapping("/api/management/health-exams")
@RequiredArgsConstructor
public class HealthExamController {
    
    private final HealthExamService healthExamService;
    
    /**
     * 体检列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getExamList(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String empi,
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("examDate").descending());
        Page<HealthExamListDTO> result = healthExamService.getExamList(
            patientId, empi, examType, startDate, endDate, pageable
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", result.getTotalElements());
        response.put("list", result.getContent());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 体检详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<HealthExamDetailDTO> getExamDetail(@PathVariable Long id) {
        HealthExamDetailDTO detail = healthExamService.getExamDetail(id);
        return ResponseEntity.ok(detail);
    }
    
    /**
     * 患者最新体检
     */
    @GetMapping("/latest")
    public ResponseEntity<HealthExamDetailDTO> getLatestExam(@RequestParam Long patientId) {
        HealthExamDetailDTO detail = healthExamService.getLatestExam(patientId);
        if (detail == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(detail);
    }
    
    /**
     * 体检统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<HealthExamService.ExamStatistics> getStatistics(@RequestParam Long patientId) {
        HealthExamService.ExamStatistics stats = healthExamService.getExamStatistics(patientId);
        return ResponseEntity.ok(stats);
    }
}

