package com.health.usercenter.management.controller;

import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.service.HealthDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/health-data")
@RequiredArgsConstructor
public class HealthDataController {

    private final HealthDataService healthDataService;

    @GetMapping("/exams/empi/{empiId}")
    public ResponseEntity<List<HealthExam>> getExamsByEmpi(@PathVariable Long empiId) {
        return ResponseEntity.ok(healthDataService.getExamsByEmpi(empiId));
    }

    @GetMapping("/exams")
    public ResponseEntity<List<HealthExam>> getExamsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(healthDataService.getExamsByDateRange(startDate, endDate));
    }

    @GetMapping("/exams/{id}")
    public ResponseEntity<HealthExam> getExamById(@PathVariable Long id) {
        return healthDataService.getExamById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/exams")
    public ResponseEntity<HealthExam> createExam(@RequestBody HealthExam exam) {
        return ResponseEntity.ok(healthDataService.createExam(exam));
    }

    @PutMapping("/exams/{id}")
    public ResponseEntity<HealthExam> updateExam(@PathVariable Long id, @RequestBody HealthExam exam) {
        return ResponseEntity.ok(healthDataService.updateExam(id, exam));
    }

    @DeleteMapping("/exams/{id}")
    public ResponseEntity<Void> deleteExam(@PathVariable Long id) {
        healthDataService.deleteExam(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/exams/{examId}/exam-results")
    public ResponseEntity<List<HealthExamExamResult>> getExamResults(@PathVariable Long examId) {
        return ResponseEntity.ok(healthDataService.getExamResults(examId));
    }

    @GetMapping("/exams/{examId}/lab-results")
    public ResponseEntity<List<HealthExamLabResult>> getLabResults(@PathVariable Long examId) {
        return ResponseEntity.ok(healthDataService.getLabResults(examId));
    }

    @PostMapping("/exams/exam-results")
    public ResponseEntity<HealthExamExamResult> addExamResult(@RequestBody HealthExamExamResult result) {
        return ResponseEntity.ok(healthDataService.addExamResult(result));
    }

    @PostMapping("/exams/lab-results")
    public ResponseEntity<HealthExamLabResult> addLabResult(@RequestBody HealthExamLabResult result) {
        return ResponseEntity.ok(healthDataService.addLabResult(result));
    }

    @GetMapping("/visits/empi/{empiId}")
    public ResponseEntity<List<OutpatientVisit>> getVisitsByEmpi(@PathVariable Long empiId) {
        return ResponseEntity.ok(healthDataService.getVisitsByEmpi(empiId));
    }

    @GetMapping("/visits")
    public ResponseEntity<List<OutpatientVisit>> getVisitsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(healthDataService.getVisitsByDateRange(startDate, endDate));
    }

    @GetMapping("/visits/{id}")
    public ResponseEntity<OutpatientVisit> getVisitById(@PathVariable Long id) {
        return healthDataService.getVisitById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/visits")
    public ResponseEntity<OutpatientVisit> createVisit(@RequestBody OutpatientVisit visit) {
        return ResponseEntity.ok(healthDataService.createVisit(visit));
    }

    @PutMapping("/visits/{id}")
    public ResponseEntity<OutpatientVisit> updateVisit(@PathVariable Long id, @RequestBody OutpatientVisit visit) {
        return ResponseEntity.ok(healthDataService.updateVisit(id, visit));
    }

    @DeleteMapping("/visits/{id}")
    public ResponseEntity<Void> deleteVisit(@PathVariable Long id) {
        healthDataService.deleteVisit(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/visits/{visitId}/diagnoses")
    public ResponseEntity<List<OutpatientDiagnosis>> getDiagnosesByVisit(@PathVariable Long visitId) {
        return ResponseEntity.ok(healthDataService.getDiagnosesByVisit(visitId));
    }

    @PostMapping("/visits/diagnoses")
    public ResponseEntity<OutpatientDiagnosis> addDiagnosis(@RequestBody OutpatientDiagnosis diagnosis) {
        return ResponseEntity.ok(healthDataService.addDiagnosis(diagnosis));
    }

    @GetMapping("/admissions/empi/{empiId}")
    public ResponseEntity<List<InpatientAdmission>> getAdmissionsByEmpi(@PathVariable Long empiId) {
        return ResponseEntity.ok(healthDataService.getAdmissionsByEmpi(empiId));
    }

    @GetMapping("/admissions/current/{empiId}")
    public ResponseEntity<InpatientAdmission> getCurrentAdmission(@PathVariable Long empiId) {
        return healthDataService.getCurrentAdmission(empiId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/admissions/{id}")
    public ResponseEntity<InpatientAdmission> getAdmissionById(@PathVariable Long id) {
        return healthDataService.getAdmissionById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/admissions")
    public ResponseEntity<InpatientAdmission> createAdmission(@RequestBody InpatientAdmission admission) {
        return ResponseEntity.ok(healthDataService.createAdmission(admission));
    }

    @PostMapping("/admissions/{id}/discharge")
    public ResponseEntity<InpatientAdmission> dischargePatient(
            @PathVariable Long id,
            @RequestParam String dischargeDiagnosis) {
        return ResponseEntity.ok(healthDataService.dischargePatient(id, dischargeDiagnosis));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(Map.of(
            "examCount", healthDataService.countExamsByDateRange(startDate, endDate),
            "visitCount", healthDataService.countVisitsByDateRange(startDate, endDate),
            "admissionCount", healthDataService.countAdmissionsByDateRange(startDate, endDate)
        ));
    }
}

