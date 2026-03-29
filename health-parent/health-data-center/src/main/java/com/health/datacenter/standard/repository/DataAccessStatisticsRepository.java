package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.DataAccessStatistics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 数据访问统计Repository
 */
@Repository
public interface DataAccessStatisticsRepository extends JpaRepository<DataAccessStatistics, Long> {

    /**
     * 根据表名、访问类型、日期查询
     */
    @Query("SELECT s FROM DataAccessStatistics s WHERE s.tableName = :tableName AND s.accessType = :accessType AND s.accessDate = :accessDate")
    Optional<DataAccessStatistics> findByTableAndTypeAndDate(
            @Param("tableName") String tableName,
            @Param("accessType") DataAccessStatistics.AccessType accessType,
            @Param("accessDate") LocalDate accessDate
    );

    /**
     * 根据表名查询统计数据
     */
    Page<DataAccessStatistics> findByTableName(String tableName, Pageable pageable);

    /**
     * 根据访问类型查询
     */
    Page<DataAccessStatistics> findByAccessType(DataAccessStatistics.AccessType accessType, Pageable pageable);

    /**
     * 根据日期范围查询
     */
    List<DataAccessStatistics> findByAccessDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 查询某个表的总访问次数（按日期范围）
     */
    @Query("SELECT COALESCE(SUM(s.accessCount), 0) FROM DataAccessStatistics s WHERE s.tableName = :tableName AND s.accessDate >= :startDate AND s.accessDate <= :endDate")
    long countTotalAccessByTableAndDateRange(
            @Param("tableName") String tableName,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * 查询热门访问的表（按访问次数排序）
     */
    @Query("SELECT s.tableName, SUM(s.accessCount) as total FROM DataAccessStatistics s WHERE s.accessDate >= :startDate GROUP BY s.tableName ORDER BY total DESC")
    List<Object[]> findTopAccessedTables(@Param("startDate") LocalDate startDate, Pageable pageable);

    /**
     * 查询某个表在指定日期的访问统计
     */
    @Query("SELECT s FROM DataAccessStatistics s WHERE s.tableName = :tableName AND s.accessDate >= :startDate AND s.accessDate <= :endDate ORDER BY s.accessDate DESC")
    List<DataAccessStatistics> findByTableAndDateRange(
            @Param("tableName") String tableName,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
