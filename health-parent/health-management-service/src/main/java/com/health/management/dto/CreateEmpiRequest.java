package com.health.management.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateEmpiRequest {
    private String name;
    private String gender;
    private LocalDate birthDate;
    private String idCard;
    private String phone;
    private String sourceSystem;
    private String sourceOrg;
    private String sourcePatientId;
    private String sourcePatientNo;
    private String sourceData;
}
