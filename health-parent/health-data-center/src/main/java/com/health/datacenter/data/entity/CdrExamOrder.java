package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * CDR检查申请表
 * 记录检查申请单信息（如CT、MRI、X光等）
 */
@Data
@Entity
@Table(name = "cdr_exam_order", indexes = {
    @Index(name = "idx_cdr_exam_order_patient", columnList = "patient_id"),
    @Index(name = "idx_cdr_exam_order_visit", columnList = "visit_id"),
    @Index(name = "idx_cdr_exam_order_date", columnList = "order_date"),
    @Index(name = "idx_cdr_exam_order_no", columnList = "order_no")
})
public class CdrExamOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", unique = true, nullable = false, length = 50)
    private String orderId;

    @Column(name = "patient_id", nullable = false, length = 50)
    private String patientId;

    @Column(name = "visit_id", length = 50)
    private String visitId;

    @Column(name = "order_no", length = 50)
    private String orderNo;

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "dept_code", length = 20)
    private String deptCode;

    @Column(name = "doctor_code", length = 20)
    private String doctorCode;

    @Column(name = "exam_items", columnDefinition = "TEXT")
    private String examItems;

    @Column(name = "exam_part", length = 200)
    private String examPart;

    @Column(length = 20)
    private String status;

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
