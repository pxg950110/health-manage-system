package com.health.usercenter.management.dto;

import java.time.LocalDate;
import java.util.List;

public class CreatePatientRequest {
    private String name;
    private String patientNo;
    private String idCard;
    private String gender;
    private LocalDate birthDate;
    private String phone;
    private String emergencyContact;
    private String emergencyPhone;
    private String province;
    private String city;
    private String district;
    private String address;
    private String bloodType;
    private List<String> allergies;
    private List<String> medicalHistory;
    private List<String> familyHistory;
    private Long primaryDoctorId;
    private Long primaryNurseId;
    private Long departmentId;
    private String riskLevel;
    private List<String> tags;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    public List<String> getAllergies() { return allergies; }
    public void setAllergies(List<String> allergies) { this.allergies = allergies; }
    public List<String> getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(List<String> medicalHistory) { this.medicalHistory = medicalHistory; }
    public List<String> getFamilyHistory() { return familyHistory; }
    public void setFamilyHistory(List<String> familyHistory) { this.familyHistory = familyHistory; }
    public Long getPrimaryDoctorId() { return primaryDoctorId; }
    public void setPrimaryDoctorId(Long primaryDoctorId) { this.primaryDoctorId = primaryDoctorId; }
    public Long getPrimaryNurseId() { return primaryNurseId; }
    public void setPrimaryNurseId(Long primaryNurseId) { this.primaryNurseId = primaryNurseId; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}

