package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;

@Data
public class PatientHistoryDTO {
    private List<DiagnosisHistoryItem> diagnoses;
    private List<LabHistoryItem> labReports;
    private List<PrescriptionHistoryItem> prescriptions;
    private List<ExamHistoryItem> examReports;
}
