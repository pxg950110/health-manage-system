package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * ICD-9手术操作实体
 */
@Data
@Entity
@Table(name = "dict_operation_icd9")
public class DictOperationIcd9 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 20)
    private String code;

    @Column(name = "op_name")
    private String opName;

    @Column(name = "op_name_en")
    private String opNameEn;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "status")
    private Integer status;
}
