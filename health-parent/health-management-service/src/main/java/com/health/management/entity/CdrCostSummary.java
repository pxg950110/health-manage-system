package com.health.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 费用月度汇总实体
 */
@Data
@Entity
@Table(name = "cdr_cost_summary")
@Table(name = "cdr_cost_summary", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"empi", "summary_month"})
})
public class CdrCostSummary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(length = 50)
    private String empi;
    
    @Column(name = "patient_name", length = 100)
    private String patientName;
    
    @Column(name = "summary_month", length = 7)
    private String summaryMonth;
    
    // 门诊费用
    @Column(name = "outpatient_count")
    private Integer outpatientCount;
    
    @Column(name = "outpatient_total", precision = 12, scale = 2)
    private BigDecimal outpatientTotal;
    
    @Column(name = "outpatient_insurance", precision = 12, scale = 2)
    private BigDecimal outpatientInsurance;
    
    @Column(name = "outpatient_self", precision = 12, scale = 2)
    private BigDecimal outpatientSelf;
    
    // 住院费用
    @Column(name = "inpatient_count")
    private Integer inpatientCount;
    
    @Column(name = "inpatient_days")
    private Integer inpatientDays;
    
    @Column(name = "inpatient_total", precision = 12, scale = 2)
    private BigDecimal inpatientTotal;
    
    @Column(name = "inpatient_insurance", precision = 12, scale = 2)
    private BigDecimal inpatientInsurance;
    
    @Column(name = "inpatient_self", precision = 12, scale = 2)
    private BigDecimal inpatientSelf;
    
    // 合计
    @Column(name = "total_fee", precision = 12, scale = 2)
    private BigDecimal totalFee;
    
    @Column(name = "total_insurance", precision = 12, scale = 2)
    private BigDecimal totalInsurance;
    
    @Column(name = "total_self", precision = 12, scale = 2)
    private BigDecimal totalSelf;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
