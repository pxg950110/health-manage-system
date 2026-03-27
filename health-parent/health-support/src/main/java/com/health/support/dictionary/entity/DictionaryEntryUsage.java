package com.health.support.dictionary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 字典条目使用记录实体
 * <p>
 * 记录字典条目被其他模块引用的情况，用于统计和依赖检查。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_dictionary_entry_usage", indexes = {
    @Index(name = "idx_usage_entry_code", columnList = "entry_code"),
    @Index(name = "idx_usage_ref", columnList = "reference_type,reference_id")
})
@EntityListeners(AuditingEntityListener.class)
public class DictionaryEntryUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 字典编码
     */
    @Column(name = "dictionary_code", nullable = false, length = 64)
    private String dictionaryCode;

    /**
     * 条目编码
     */
    @Column(name = "entry_code", nullable = false, length = 64)
    private String entryCode;

    /**
     * 引用类型（如：chronic_disease_config, cdr_binding 等）
     */
    @Column(name = "reference_type", nullable = false, length = 64)
    private String referenceType;

    /**
     * 引用ID
     */
    @Column(name = "reference_id", nullable = false)
    private Long referenceId;

    /**
     * 引用名称（用于显示）
     */
    @Column(name = "reference_name", length = 256)
    private String referenceName;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
