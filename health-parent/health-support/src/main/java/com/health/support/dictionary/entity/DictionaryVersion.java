package com.health.support.dictionary.entity;

import com.health.support.dictionary.enums.DictionaryStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 数据字典版本实体
 * <p>
 * 用于存储数据字典的版本历史记录，支持字典的版本管理和回滚功能。
 * 每次字典发布或重大修改时创建新的版本记录。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sys_dictionary_version", indexes = {
    @Index(name = "idx_version_dictionary_code", columnList = "dictionary_code"),
    @Index(name = "idx_version_version", columnList = "version"),
    @Index(name = "idx_version_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
public class DictionaryVersion {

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
     * 版本号
     */
    @Column(name = "version", nullable = false, length = 32)
    private String version;

    /**
     * 版本描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 版本状态
     */
    @Column(name = "status", length = 16)
    @Enumerated(EnumType.STRING)
    private DictionaryStatus status = DictionaryStatus.DRAFT;

    /**
     * 版本快照，JSON格式存储该版本的条目数据
     */
    @Column(name = "snapshot", columnDefinition = "LONGTEXT")
    private String snapshot;

    /**
     * 变更日志
     */
    @Column(name = "change_log", columnDefinition = "TEXT")
    private String changeLog;

    /**
     * 快照URL
     */
    @Column(name = "snapshot_url", length = 512)
    private String snapshotUrl;

    /**
     * 校验和
     */
    @Column(name = "checksum", length = 64)
    private String checksum;

    /**
     * 条目数量
     */
    @Column(name = "entry_count")
    private Integer entryCount;

    /**
     * 是否为当前激活版本
     */
    @Column(name = "is_active")
    private Boolean isActive = false;

    /**
     * 发布时间
     */
    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    /**
     * 发布人
     */
    @Column(name = "published_by", length = 64)
    private String publishedBy;

    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 实体持久化前的回调方法
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
