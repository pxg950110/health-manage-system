package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;

@Data
public class ExamHistoryItem {
    private String reportId;
    private String reportNo;
    private String examType;
    private String examPart;
    private String examDate;
    private String conclusion;
    private String reportDoctor;
    private List<String> imageUrls;
}
