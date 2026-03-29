package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 药品字典实体
 */
@Data
@Entity
@Table(name = "dict_drug")
public class DictDrug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 50)
    private String code;

    @Column(name = "name")
    private String name;

    @Column(name = "atc_code", length = 20)
    private String atcCode;

    @Column(name = "dosage_form", length = 50)
    private String dosageForm;

    @Column(name = "strength", length = 100)
    private String strength;

    @Column(name = "manufacturer", length = 200)
    private String manufacturer;
}
