package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * ICD-10疾病诊断实体
 */
@Data
@Entity
@Table(name = "dict_diagnosis_icd10")
public class DictDiagnosisIcd10 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 20)
    private String code;

    @Column(name = "icd_name")
    private String icdName;

    @Column(name = "icd_name_en")
    private String icdNameEn;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "status")
    private Integer status;
}
