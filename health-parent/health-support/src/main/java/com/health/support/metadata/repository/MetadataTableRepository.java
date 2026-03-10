package com.health.support.metadata.repository;

import com.health.support.metadata.entity.MetadataTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 元数据表 Repository
 */
@Repository
public interface MetadataTableRepository extends JpaRepository<MetadataTable, Long> {

    /**
     * 根据表编码查询
     */
    Optional<MetadataTable> findByTableCode(String tableCode);

    /**
     * 根据模块编码查询表列表
     */
    List<MetadataTable> findByModuleCode(String moduleCode);

    /**
     * 根据状态查询表列表
     */
    List<MetadataTable> findByStatus(String status);

    /**
     * 根据状态和模块查询表列表
     */
    List<MetadataTable> findByStatusAndModuleCode(String status, String moduleCode);

    /**
     * 查询已发布的表列表（排除逻辑删除）
     */
    @Query("SELECT t FROM MetadataTable t WHERE t.status = 'published' AND t.isDeleted = false ORDER BY t.createdAt DESC")
    List<MetadataTable> findPublishedTables();

    /**
     * 根据表名模糊查询
     */
    @Query("SELECT t FROM MetadataTable t WHERE (t.tableName LIKE %:keyword% OR t.tableComment LIKE %:keyword%) AND t.isDeleted = false")
    List<MetadataTable> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 检查表编码是否存在
     */
    boolean existsByTableCode(String tableCode);
}
