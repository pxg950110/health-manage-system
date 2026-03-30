package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.DataReleaseLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 数据发布记录Repository
 */
@Repository
public interface DataReleaseLogRepository extends JpaRepository<DataReleaseLog, Long> {

    /**
     * 根据版本ID查询发布记录
     */
    List<DataReleaseLog> findByVersionId(Long versionId);

    /**
     * 根据表名查询发布记录
     */
    Page<DataReleaseLog> findByTableName(String tableName, Pageable pageable);

    /**
     * 根据发布类型查询
     */
    List<DataReleaseLog> findByReleaseType(DataReleaseLog.ReleaseType releaseType);

    /**
     * 根据发布时间范围查询
     */
    List<DataReleaseLog> findByReleasedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据版本ID和表名查询
     */
    @Query("SELECT r FROM DataReleaseLog r WHERE r.versionId = :versionId AND r.tableName = :tableName")
    Optional<DataReleaseLog> findByVersionIdAndTableName(@Param("versionId") Long versionId, @Param("tableName") String tableName);

    /**
     * 查询某个表的最新发布记录
     */
    @Query("SELECT r FROM DataReleaseLog r WHERE r.tableName = :tableName ORDER BY r.releasedAt DESC")
    List<DataReleaseLog> findLatestByTableName(@Param("tableName") String tableName, Pageable pageable);

    /**
     * 统计某个版本的所有发布记录数
     */
    long countByVersionId(Long versionId);
}
