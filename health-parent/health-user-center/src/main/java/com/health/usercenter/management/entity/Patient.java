package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
public class Patient {

    /**
     * 患者状态枚举
     */
    public enum PatientStatus {
        ACTIVE("active", "正常"),
        INACTIVE("inactive", "停用"),
        MERGED("merged", "已合并"),
        DECEASED("deceased", "已故");

        private final String code;
        private final String description;

        PatientStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static PatientStatus fromCode(String code) {
            for (PatientStatus status : values()) {
                if (status.code.equalsIgnoreCase(code)) {
                    return status;
                }
            }
            return ACTIVE;
        }
    }

    /**
     * 风险等级枚举
     */
    public enum RiskLevel {
        LOW("low", "低风险"),
        MEDIUM("medium", "中风险"),
        HIGH("high", "高风险"),
        CRITICAL("critical", "危急");

        private final String code;
        private final String description;

        RiskLevel(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static RiskLevel fromCode(String code) {
            for (RiskLevel level : values()) {
                if (level.code.equalsIgnoreCase(code)) {
                    return level;
                }
            }
            return LOW;
        }
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "patient_no", unique = true, nullable = false, length = 50)
    private String patientNo;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "id_card", length = 18)
    private String idCard;

    @Column(name = "gender", length = 10)
    private String gender;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "address")
    private String address;

    @Column(name = "province", length = 50)
    private String province;

    @Column(name = "city", length = 50)
    private String city;

    @Column(name = "district", length = 50)
    private String district;

    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContact;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyPhone;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "primary_doctor_id")
    private Long primaryDoctorId;

    @Column(name = "primary_nurse_id")
    private Long primaryNurseId;

    @Column(name = "empi_id", length = 50)
    private String empiId;

    @Column(name = "blood_type", length = 10)
    private String bloodType;

    @Transient
    private String allergies;

    @Transient
    private String medicalHistory;

    @Transient
    private String familyHistory;

    @Column(name = "status", length = 20)
    private String status = "active";

    @Column(name = "risk_level", length = 20)
    private String riskLevel = "low";

    /**
     * 主患者ID（当此患者被合并时指向主患者）
     */
    @Column(name = "master_id")
    private Long masterId;

    /**
     * 合并时间
     */
    @Column(name = "merged_at")
    private LocalDateTime mergedAt;

    @Transient
    private String tags;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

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

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public Long getPrimaryDoctorId() { return primaryDoctorId; }
    public void setPrimaryDoctorId(Long primaryDoctorId) { this.primaryDoctorId = primaryDoctorId; }

    public Long getPrimaryNurseId() { return primaryNurseId; }
    public void setPrimaryNurseId(Long primaryNurseId) { this.primaryNurseId = primaryNurseId; }

    public String getEmpiId() { return empiId; }
    public void setEmpiId(String empiId) { this.empiId = empiId; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }

    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    public String getFamilyHistory() { return familyHistory; }
    public void setFamilyHistory(String familyHistory) { this.familyHistory = familyHistory; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public Long getMasterId() { return masterId; }
    public void setMasterId(Long masterId) { this.masterId = masterId; }

    public LocalDateTime getMergedAt() { return mergedAt; }
    public void setMergedAt(LocalDateTime mergedAt) { this.mergedAt = mergedAt; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

