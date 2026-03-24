package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR植入物记录实体
 * 记录手术植入物相关信息
 */
@Data
@Entity
@Table(name = "cdr_implant_record", indexes = {
    @Index(name = "idx_cdr_implant_surgery", columnList = "surgery_id"),
    @Index(name = "idx_cdr_implant_type", columnList = "implant_type"),
    @Index(name = "idx_cdr_implant_batch", columnList = "batch_no"),
    @Index(name = "idx_cdr_implant_expiry", columnList = "expiry_date")
})
public class CdrImplantRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "surgery_id", length = 50)
    private String surgeryId;

    /**
     * 植入物类型
     */
    @Column(name = "implant_type", length = 100)
    private String implantType;

    /**
     * 植入物名称
     */
    @Column(name = "implant_name", length = 200)
    private String implantName;

    /**
     * 生产厂家
     */
    @Column(name = "manufacturer", length = 100)
    private String manufacturer;

    /**
     * 型号规格
     */
    @Column(name = "model", length = 100)
    private String model;

    /**
     * 批次号
     */
    @Column(name = "batch_no", length = 50)
    private String batchNo;

    /**
     * 有效期
     */
    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    /**
     * 注册证号
     */
    @Column(name = "registration_no", length = 100)
    private String registrationNo;

    /**
     * 植入部位
     */
    @Column(name = "implant_site", length = 200)
    private String implantSite;

    /**
     * 植入数量
     */
    @Column(name = "quantity")
    private Integer quantity;

    /**
     * 单价
     */
    @Column(name = "unit_price", precision = 12, scale = 2)
    private Double unitPrice;

    /**
     * 备注
     */
    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    /**
     * 来源系统
     */
    @Column(name = "source_system", length = 50)
    private String sourceSystem;

    @Column(name = "created_at", updatable = false)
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
}
