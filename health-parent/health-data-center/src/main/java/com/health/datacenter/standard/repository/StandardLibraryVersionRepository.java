package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.StandardLibraryVersion;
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
 * 标准库版本管理Repository
 */
@Repository
public interface StandardLibraryVersionRepository extends JpaRepository<StandardLibraryVersion, Long> {

    /**
     * 根据版本编码查询
     */
    Optional<StandardLibraryVersion> findByVersionCode(String versionCode);

    /**
     * 根据状态查询版本列表
     */
    Page<StandardLibraryVersion> findByStatus(StandardLibraryVersion.VersionStatus status, Pageable pageable);

    /**
     * 根据发布日期范围查询
     */
    List<StandardLibraryVersion> findByReleaseDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * 查询已发布的最新版本
     */
    @Query("SELECT v FROM StandardLibraryVersion v WHERE v.status = 'PUBLISHED' ORDER BY v.releaseDate DESC, v.id DESC")
    Optional<StandardLibraryVersion> findLatestPublishedVersion();

    /**
     * 查询指定状态的所有版本（按发布日期降序）
     */
    @Query("SELECT v FROM StandardLibraryVersion v WHERE v.status = :status ORDER BY v.releaseDate DESC")
    List<StandardLibraryVersion> findAllByStatusOrderByReleaseDateDesc(@Param("status") StandardLibraryVersion.VersionStatus status);

    /**
     * 检查版本编码是否存在
     */
    boolean existsByVersionCode(String versionCode);
}
