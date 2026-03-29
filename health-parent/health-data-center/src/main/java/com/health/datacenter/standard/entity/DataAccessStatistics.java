package com.health.datacenter.standard.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

/**
 * 数据访问统计实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "data_access_statistics",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"table_name", "access_type", "access_date"})
    }
)
@Comment("数据访问统计表")
public class DataAccessStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_name", nullable = false, length = 100)
    @Comment("数据表名")
    private String tableName;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_type", nullable = false, length = 20)
    @Comment("访问类型: QUERY/DOWNLOAD/API")
    private AccessType accessType;

    @Column(name = "access_count")
    @Comment("访问次数")
    private Integer accessCount = 0;

    @Column(name = "last_access_at")
    @Comment("最后访问时间")
    private java.time.LocalDateTime lastAccessAt;

    @Column(name = "access_date", nullable = false)
    @Comment("访问日期")
    private java.time.LocalDate accessDate = java.time.LocalDate.now();

    /**
     * 访问类型枚举
     */
    public enum AccessType {
        QUERY,     // 查询访问
        DOWNLOAD,  // 下载访问
        API        // API调用
    }

    /**
     * 增加访问次数
     */
    public void incrementAccess() {
        this.accessCount++;
        this.lastAccessAt = java.time.LocalDateTime.now();
    }
}
