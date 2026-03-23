package com.health.usercenter.management.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientDTO {
    private Long id;
    private String patientNo;
    private String name;
    private String idCard;
    private String gender;
    private LocalDate birthDate;
    private Integer age;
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
    private String primaryDoctorName;
    private Long primaryNurseId;
    private String primaryNurseName;
    private Long departmentId;
    private String departmentName;
    private String status;
    private String riskLevel;
    private List<TagDTO> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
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
    public String getPrimaryDoctorName() { return primaryDoctorName; }
    public void setPrimaryDoctorName(String primaryDoctorName) { this.primaryDoctorName = primaryDoctorName; }
    public Long getPrimaryNurseId() { return primaryNurseId; }
    public void setPrimaryNurseId(Long primaryNurseId) { this.primaryNurseId = primaryNurseId; }
    public String getPrimaryNurseName() { return primaryNurseName; }
    public void setPrimaryNurseName(String primaryNurseName) { this.primaryNurseName = primaryNurseName; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public List<TagDTO> getTags() { return tags; }
    public void setTags(List<TagDTO> tags) { this.tags = tags; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

