package com.health.support.dictionary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 数据字典条目实体
 * <p>
 * 用于存储数据字典的具体条目数据，每个字典可以包含多个条目。
 * 条目包括编码、名称、值、排序等属性，支持层级关系。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_dictionary_entry", indexes = {
    @Index(name = "idx_entry_dictionary_code", columnList = "dictionary_code"),
    @Index(name = "idx_entry_code", columnList = "code"),
    @Index(name = "idx_entry_parent_code", columnList = "parent_code")
})
@EntityListeners(AuditingEntityListener.class)
public class DictionaryEntry {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属字典编码
     */
    @Column(name = "dictionary_code", nullable = false, length = 64)
    private String dictionaryCode;

    /**
     * 条目编码
     */
    @Column(name = "code", nullable = false, length = 64)
    private String code;

    /**
     * 条目名称
     */
    @Column(name = "name", nullable = false, length = 128)
    private String name;

    /**
     * 条目值
     */
    @Column(name = "value", length = 256)
    private String value;

    /**
     * 条目简称
     */
    @Column(name = "short_name", length = 64)
    private String shortName;

    /**
     * 条目描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 父级条目编码，用于构建条目层级关系
     */
    @Column(name = "parent_code", length = 128)
    private String parentCode;

    /**
     * 层级深度
     */
    @Column(name = "level")
    private Integer level = 1;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 是否启用
     */
    @Column(name = "is_enabled")
    private Boolean isEnabled = true;

    /**
     * 是否为默认选项
     */
    @Column(name = "is_default")
    private Boolean isDefault = false;

    /**
     * 扩展属性，JSON格式存储
     */
    @Column(name = "attributes", columnDefinition = "JSON")
    private String attributes;

    /**
     * 版本号，用于版本控制
     */
    @Column(name = "version", length = 32)
    private String version;

    /**
     * 是否为标准条目（系统预置）
     */
    @Column(name = "is_standard")
    private Boolean isStandard = false;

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

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    /**
     * 实体持久化前的回调方法
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    /**
     * 实体更新前的回调方法
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
