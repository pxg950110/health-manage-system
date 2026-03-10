package com.health.datacenter.data.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OutpatientVisitDTO {
    private Long id;
    private Long empiId;
    private String visitNo;
    private LocalDate visitDate;
    private String visitType;
    private String deptName;
    private String doctorName;
    private String chiefComplaint;
    private String diagnosisText;
    private String treatmentPlan;
    private String status;
}
