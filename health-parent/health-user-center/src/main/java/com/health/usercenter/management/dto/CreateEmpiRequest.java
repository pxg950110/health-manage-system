package com.health.usercenter.management.dto;

import java.time.LocalDate;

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

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public String getSourceOrg() { return sourceOrg; }
    public void setSourceOrg(String sourceOrg) { this.sourceOrg = sourceOrg; }
    public String getSourcePatientId() { return sourcePatientId; }
    public void setSourcePatientId(String sourcePatientId) { this.sourcePatientId = sourcePatientId; }
    public String getSourcePatientNo() { return sourcePatientNo; }
    public void setSourcePatientNo(String sourcePatientNo) { this.sourcePatientNo = sourcePatientNo; }
    public String getSourceData() { return sourceData; }
    public void setSourceData(String sourceData) { this.sourceData = sourceData; }
}

