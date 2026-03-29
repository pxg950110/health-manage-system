package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 数据发布记录实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "data_release_log")
@Comment("数据发布记录表")
public class DataReleaseLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id")
    @Comment("关联版本ID")
    private Long versionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "release_type", nullable = false, length = 50)
    @Comment("发布类型: FULL/INCREMENTAL")
    private ReleaseType releaseType;

    @Column(name = "table_name", nullable = false, length = 100)
    @Comment("数据表名")
    private String tableName;

    @Column(name = "record_count")
    @Comment("记录数量")
    private Integer recordCount = 0;

    @Column(name = "file_path", length = 500)
    @Comment("文件路径")
    private String filePath;

    @Column(name = "file_size")
    @Comment("文件大小(字节)")
    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_format", length = 20)
    @Comment("文件格式: CSV/JSON/SQL")
    private FileFormat fileFormat;

    @Column(name = "checksum", length = 64)
    @Comment("文件校验和(SHA256)")
    private String checksum;

    @Column(name = "released_at", updatable = false)
    @Comment("发布时间")
    private java.time.LocalDateTime releasedAt = java.time.LocalDateTime.now();

    @Column(name = "released_by", length = 100)
    @Comment("发布人")
    private String releasedBy;

    /**
     * 发布类型枚举
     */
    public enum ReleaseType {
        FULL,         // 全量发布
        INCREMENTAL   // 增量发布
    }

    /**
     * 文件格式枚举
     */
    public enum FileFormat {
        CSV,          // CSV格式
        JSON,         // JSON格式
        SQL           // SQL格式
    }
}
