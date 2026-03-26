package com.health.support.dictionary.entity;

import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.enums.DictionaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 数据字典实体
 * <p>
 * 用于存储数据字典的基本信息，包括字典编码、名称、类型、状态等。
 * 数据字典用于系统中的各种下拉选项、分类数据等标准化数据管理。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_dictionary", indexes = {
    @Index(name = "idx_dictionary_code", columnList = "code"),
    @Index(name = "idx_dictionary_parent_code", columnList = "parent_code"),
    @Index(name = "idx_dictionary_tenant_id", columnList = "tenant_id")
})
@EntityListeners(AuditingEntityListener.class)
public class Dictionary {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 字典编码，唯一标识
     * 注意：唯一约束在数据库层面是 (code, tenant_id) 组合
     */
    @Column(name = "code", nullable = false, length = 64)
    private String code;

    /**
     * 字典名称
     */
    @Column(name = "name", nullable = false, length = 128)
    private String name;

    /**
     * 字典类型
     */
    @Column(name = "type", nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private DictionaryType type;

    /**
     * 字典描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 父级字典编码，用于构建字典层级关系
     */
    @Column(name = "parent_code", length = 64)
    private String parentCode;

    /**
     * 租户ID，用于多租户隔离
     */
    @Column(name = "tenant_id")
    private Long tenantId;

    /**
     * 字典状态
     */
    @Column(name = "status", length = 16)
    @Enumerated(EnumType.STRING)
    private DictionaryStatus status = DictionaryStatus.DRAFT;

    /**
     * 当前版本号
     */
    @Column(name = "current_version", length = 32)
    private String currentVersion;

    /**
     * 字典配置，JSON格式存储扩展配置
     */
    @Column(name = "settings", columnDefinition = "JSON")
    private String settings;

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
