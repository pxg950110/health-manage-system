package com.health.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 体检检验结果实体 (血液、尿液等)
 */
@Data
@Getter
@Setter
@Entity
@Table(name = "health_exam_lab_results")
public class HealthExamLabResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "exam_id")
    private Long examId;
    
    @Column(name = "lab_category", length = 100)
    private String labCategory;
    
    @Column(name = "lab_item_name", length = 200)
    private String labItemName;
    
    @Column(name = "lab_item_code", length = 50)
    private String labItemCode;
    
    @Column(name = "result_value", precision = 10, scale = 4)
    private BigDecimal resultValue;
    
    @Column(name = "result_unit", length = 50)
    private String resultUnit;
    
    @Column(name = "reference_min", precision = 10, scale = 4)
    private BigDecimal referenceMin;
    
    @Column(name = "reference_max", precision = 10, scale = 4)
    private BigDecimal referenceMax;
    
    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;
    
    @Column(name = "abnormal_flag", length = 10)
    private String abnormalFlag;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
