package com.health.usercenter.management.controller;

import com.health.usercenter.management.dto.CostStatisticsDTO;
import com.health.usercenter.management.entity.CdrCostSummary;
import com.health.usercenter.management.entity.CdrInpatientCost;
import com.health.usercenter.management.entity.CdrOutpatientCost;
import com.health.usercenter.management.service.CdrCostService;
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
import java.util.List;
import java.util.Map;

/**
 * CDR费用管理Controller
 */
@RestController
@RequestMapping("/api/management/cdr/cost")
@RequiredArgsConstructor
public class CdrCostController {
    
    private final CdrCostService cdrCostService;
    
    /**
     * 门诊费用列表
     */
    @GetMapping("/outpatient")
    public ResponseEntity<Map<String, Object>> getOutpatientCostList(
            @RequestParam(required = false) String empi,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("visitDate").descending());
        Page<CdrOutpatientCost> result = cdrCostService.getOutpatientCostList(empi, startDate, endDate, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", result.getTotalElements());
        response.put("list", result.getContent());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 住院费用列表
     */
    @GetMapping("/inpatient")
    public ResponseEntity<Map<String, Object>> getInpatientCostList(
            @RequestParam(required = false) String empi,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("admissionDate").descending());
        Page<CdrInpatientCost> result = cdrCostService.getInpatientCostList(empi, startDate, endDate, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", result.getTotalElements());
        response.put("list", result.getContent());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 费用月度汇总
     */
    @GetMapping("/summary")
    public ResponseEntity<List<CdrCostSummary>> getCostSummary(
            @RequestParam String empi,
            @RequestParam(required = false) String startMonth,
            @RequestParam(required = false) String endMonth) {
        
        List<CdrCostSummary> summary = cdrCostService.getCostSummary(empi, startMonth, endMonth);
        return ResponseEntity.ok(summary);
    }
    
    /**
     * 费用统计
     */
    @GetMapping("/statistics")
    public ResponseEntity<CostStatisticsDTO> getCostStatistics(@RequestParam String empi) {
        CostStatisticsDTO statistics = cdrCostService.getCostStatistics(empi);
        return ResponseEntity.ok(statistics);
    }
}

