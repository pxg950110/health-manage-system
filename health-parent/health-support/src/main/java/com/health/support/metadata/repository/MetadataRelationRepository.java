package com.health.support.metadata.repository;

import com.health.support.metadata.entity.MetadataRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 元数据关联关系 Repository
 */
@Repository
public interface MetadataRelationRepository extends JpaRepository<MetadataRelation, Long> {

    /**
     * 根据关联编码查询
     */
    Optional<MetadataRelation> findByRelationCode(String relationCode);

    /**
     * 根据源表ID查询关联关系
     */
    List<MetadataRelation> findBySourceTableId(Long sourceTableId);

    /**
     * 根据目标表ID查询关联关系
     */
    List<MetadataRelation> findByTargetTableId(Long targetTableId);

    /**
     * 根据关联类型查询
     */
    List<MetadataRelation> findByRelationType(String relationType);

    /**
     * 查询表的所有关联关系（作为源表或目标表）
     */
    @Query("SELECT r FROM MetadataRelation r WHERE (r.sourceTableId = :tableId OR r.targetTableId = :tableId) AND r.isActive = true")
    List<MetadataRelation> findRelationsByTableId(@Param("tableId") Long tableId);

    /**
     * 检查关联编码是否存在
     */
    boolean existsByRelationCode(String relationCode);

    /**
     * 根据中间表查询多对多关系
     */
    @Query("SELECT r FROM MetadataRelation r WHERE r.joinTableId = :tableId AND r.relationType = 'many_to_many'")
    List<MetadataRelation> findManyToManyRelationsByJoinTable(@Param("tableId") Long tableId);
}
