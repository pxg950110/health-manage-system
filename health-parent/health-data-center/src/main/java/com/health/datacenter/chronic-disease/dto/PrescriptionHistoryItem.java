package com.health.datacenter.chronicdisease.dto;

import lombok.Data;

import java.util.List;

@Data
public class PrescriptionHistoryItem {
    private String prescriptionId;
    private String prescriptionNo;
    private String prescriptionDate;
    private String department;
    private String doctor;
    private List<PrescriptionDrugItem> items;
}
