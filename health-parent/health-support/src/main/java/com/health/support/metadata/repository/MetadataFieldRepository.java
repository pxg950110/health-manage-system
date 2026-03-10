package com.health.support.metadata.repository;

import com.health.support.metadata.entity.MetadataField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 元数据字段 Repository
 */
@Repository
public interface MetadataFieldRepository extends JpaRepository<MetadataField, Long> {

    /**
     * 根据表ID查询字段列表
     */
    List<MetadataField> findByTableIdOrderBySortOrder(Long tableId);

    /**
     * 根据表ID和字段编码查询
     */
    List<MetadataField> findByTableIdAndFieldCode(Long tableId, String fieldCode);

    /**
     * 根据表ID查询主键字段
     */
    @Query("SELECT f FROM MetadataField f WHERE f.tableId = :tableId AND f.isPrimaryKey = true")
    List<MetadataField> findPrimaryKeysByTableId(@Param("tableId") Long tableId);

    /**
     * 根据字段类型查询字段列表
     */
    List<MetadataField> findByFieldType(String fieldType);

    /**
     * 根据输入类型查询字段列表
     */
    List<MetadataField> findByInputType(String inputType);

    /**
     * 根据字典类型查询字段列表
     */
    List<MetadataField> findByDictType(String dictType);
}
