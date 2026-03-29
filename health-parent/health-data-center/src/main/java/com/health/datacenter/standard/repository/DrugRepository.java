package com.health.datacenter.standard.repository;

import com.health.datacenter.standard.entity.DictDrug;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 药品Repository
 */
@Repository
public interface DrugRepository extends JpaRepository<DictDrug, Long> {

    /**
     * 根据编码查询
     */
    List<DictDrug> findByCodeContaining(String code);

    /**
     * 根据名称模糊查询
     */
    @Query("SELECT d FROM DictDrug d WHERE d.name LIKE %:name%")
    List<DictDrug> findByNameContaining(@Param("name") String name);

    /**
     * 根据ATC编码查询
     */
    List<DictDrug> findByAtcCodeContaining(String atcCode);

    /**
     * 统计总数
     */
    @Query("SELECT COUNT(d) FROM DictDrug d")
    Long countAll();

    /**
     * 分页查询
     */
    Page<DictDrug> findAll(Pageable pageable);
}
