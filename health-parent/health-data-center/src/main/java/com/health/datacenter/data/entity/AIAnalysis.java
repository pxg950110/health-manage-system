package com.health.datacenter.data.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI分析记录实体类 - Spring Data JPA
 */
@Data
@Entity
@Table(name = "ai_analyses")
public class AIAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 分析类型 (风险评估, 诊断建议, 问卷分析, 健康建议)
     */
    @Column(name = "analysis_type", nullable = false, length = 50)
    private String analysisType;

    /**
     * 输入数据（JSON格式）
     */
    @Column(name = "input_data", columnDefinition = "TEXT")
    private String inputData;

    /**
     * 分析结果（JSON格式）
     */
    @Column(name = "result", columnDefinition = "TEXT")
    private String result;

    /**
     * 置信度分数 (0-1)
     */
    @Column(name = "confidence_score", nullable = false, precision = 2, scale = 1)
    private BigDecimal confidenceScore;

    /**
     * 使用的模型名称
     */
    @Column(name = "model_used", nullable = false, length = 100)
    private String modelUsed;

    /**
     * 推荐建议（JSON格式）
     */
    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
