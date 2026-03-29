package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.DictOperationIcd9;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ICD-9手术操作Repository
 */
@Repository
public interface OperationRepository extends JpaRepository<DictOperationIcd9, Long> {

    /**
     * 根据编码查询
     */
    List<DictOperationIcd9> findByCodeContaining(String code);

    /**
     * 根据名称模糊查询
     */
    @Query("SELECT o FROM DictOperationIcd9 o WHERE o.opName LIKE %:name%")
    List<DictOperationIcd9> findByOpNameContaining(@Param("name") String name);

    /**
     * 根据英文名称模糊查询
     */
    @Query("SELECT o FROM DictOperationIcd9 o WHERE o.opNameEn LIKE %:nameEn%")
    List<DictOperationIcd9> findByOpNameEnContaining(@Param("nameEn") String nameEn);

    /**
     * 根据分类查询
     */
    List<DictOperationIcd9> findByCategory(String category);

    /**
     * 统计总数
     */
    @Query("SELECT COUNT(o) FROM DictOperationIcd9 o")
    Long countAll();

    /**
     * 分页查询
     */
    Page<DictOperationIcd9> findAll(Pageable pageable);
}
