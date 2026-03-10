package com.health.usercenter.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "dict_drug")
public class DictDrug {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drug_code", unique = true, nullable = false, length = 50)
    private String drugCode;

    @Column(name = "drug_name", nullable = false, length = 200)
    private String drugName;

    @Column(name = "drug_spec", length = 100)
    private String drugSpec;

    @Column(name = "drug_form", length = 50)
    private String drugForm;

    @Column(name = "drug_class", length = 50)
    private String drugClass;

    @Column(length = 20)
    private String unit;

    @Column(length = 200)
    private String manufacturer;

    @Column(length = 200)
    private String tradeName;

    @Column(length = 100)
    private String specification;

    @Column(length = 50)
    private String drugCategory;

    @Column(length = 50)
    private String drugType;

    @Column(name = "drug_name_en", length = 200)
    private String drugNameEn;

    @Column(length = 200)
    private String genericName;

    @Column(name = "atc_code", length = 20)
    private String atcCode;

    @Column(columnDefinition = "TEXT")
    private String pharmacology;

    @Column(columnDefinition = "TEXT")
    private String indication;

    @Column(columnDefinition = "TEXT")
    private String contraindication;

    @Column(name = "storage_condition", columnDefinition = "TEXT")
    private String storageCondition;

    @Column(name = "approval_no", length = 50)
    private String approvalNo;

    @Column(name = "is_otc")
    private Boolean isOtc = false;

    @Column(name = "is_prescription")
    private Boolean isPrescription = true;

    @Column(name = "adverse_reaction", columnDefinition = "TEXT")
    private String adverseReaction;

    @Column(name = "dosage_form", length = 50)
    private String dosageForm;

    @Column(name = "is_narcotic")
    private Boolean isNarcotic = false;

    @Column(name = "is_psychotropic")
    private Boolean isPsychotropic = false;

    @Column(name = "is_antibiotic")
    private Boolean isAntibiotic = false;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDrugCode() { return drugCode; }
    public void setDrugCode(String drugCode) { this.drugCode = drugCode; }
    public String getDrugName() { return drugName; }
    public void setDrugName(String drugName) { this.drugName = drugName; }
    public String getDrugSpec() { return drugSpec; }
    public void setDrugSpec(String drugSpec) { this.drugSpec = drugSpec; }
    public String getDrugForm() { return drugForm; }
    public void setDrugForm(String drugForm) { this.drugForm = drugForm; }
    public String getDrugClass() { return drugClass; }
    public void setDrugClass(String drugClass) { this.drugClass = drugClass; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getTradeName() { return tradeName; }
    public void setTradeName(String tradeName) { this.tradeName = tradeName; }
    public String getSpecification() { return specification; }
    public void setSpecification(String specification) { this.specification = specification; }
    public String getDrugCategory() { return drugCategory; }
    public void setDrugCategory(String drugCategory) { this.drugCategory = drugCategory; }
    public String getDrugType() { return drugType; }
    public void setDrugType(String drugType) { this.drugType = drugType; }
    public String getDrugNameEn() { return drugNameEn; }
    public void setDrugNameEn(String drugNameEn) { this.drugNameEn = drugNameEn; }
    public String getGenericName() { return genericName; }
    public void setGenericName(String genericName) { this.genericName = genericName; }
    public String getAtcCode() { return atcCode; }
    public void setAtcCode(String atcCode) { this.atcCode = atcCode; }
    public String getPharmacology() { return pharmacology; }
    public void setPharmacology(String pharmacology) { this.pharmacology = pharmacology; }
    public String getIndication() { return indication; }
    public void setIndication(String indication) { this.indication = indication; }
    public String getContraindication() { return contraindication; }
    public void setContraindication(String contraindication) { this.contraindication = contraindication; }
    public String getStorageCondition() { return storageCondition; }
    public void setStorageCondition(String storageCondition) { this.storageCondition = storageCondition; }
    public String getApprovalNo() { return approvalNo; }
    public void setApprovalNo(String approvalNo) { this.approvalNo = approvalNo; }
    public Boolean getIsOtc() { return isOtc; }
    public void setIsOtc(Boolean isOtc) { this.isOtc = isOtc; }
    public Boolean getIsPrescription() { return isPrescription; }
    public void setIsPrescription(Boolean isPrescription) { this.isPrescription = isPrescription; }
    public String getAdverseReaction() { return adverseReaction; }
    public void setAdverseReaction(String adverseReaction) { this.adverseReaction = adverseReaction; }
    public String getDosageForm() { return dosageForm; }
    public void setDosageForm(String dosageForm) { this.dosageForm = dosageForm; }
    public Boolean getIsNarcotic() { return isNarcotic; }
    public void setIsNarcotic(Boolean isNarcotic) { this.isNarcotic = isNarcotic; }
    public Boolean getIsPsychotropic() { return isPsychotropic; }
    public void setIsPsychotropic(Boolean isPsychotropic) { this.isPsychotropic = isPsychotropic; }
    public Boolean getIsAntibiotic() { return isAntibiotic; }
    public void setIsAntibiotic(Boolean isAntibiotic) { this.isAntibiotic = isAntibiotic; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

