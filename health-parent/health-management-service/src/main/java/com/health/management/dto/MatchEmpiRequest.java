package com.health.management.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class MatchEmpiRequest {
    private String name;
    private String gender;
    private LocalDate birthDate;
    private String idCard;
    private String phone;
    private String sourceSystem;
    private String sourcePatientId;
}
