package com.health.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * 体检检查结果实体 (超声、影像、心电图等)
 */
@Data
@Getter
@Setter
@Entity
@Table(name = "health_exam_exam_results")
public class HealthExamExamResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "exam_id")
    private Long examId;
    
    @Column(name = "exam_category", length = 100)
    private String examCategory;
    
    @Column(name = "exam_item_name", length = 200)
    private String examItemName;
    
    @Column(name = "exam_item_code", length = 50)
    private String examItemCode;
    
    @Column(name = "result_value", columnDefinition = "TEXT")
    private String resultValue;
    
    @Column(name = "is_abnormal")
    private Boolean isAbnormal = false;
    
    @Column(name = "examiner_comment", columnDefinition = "TEXT")
    private String examinerComment;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
