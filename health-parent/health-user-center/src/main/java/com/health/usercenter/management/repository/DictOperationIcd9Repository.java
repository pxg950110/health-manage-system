package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.DictOperationIcd9;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DictOperationIcd9Repository extends JpaRepository<DictOperationIcd9, Long> {
    
    Optional<DictOperationIcd9> findByOpCode(String opCode);
    
    List<DictOperationIcd9> findByParentCode(String parentCode);
    
    List<DictOperationIcd9> findByChapter(String chapter);
    
    List<DictOperationIcd9> findByCategory(String category);

    List<DictOperationIcd9> findByOpLevel(String opLevel);

    @Query("SELECT o FROM DictOperationIcd9 o WHERE o.status = 1")
    List<DictOperationIcd9> findActive();
    
    @Query("SELECT o FROM DictOperationIcd9 o WHERE o.opCode LIKE :prefix%")
    List<DictOperationIcd9> findByCodePrefix(@Param("prefix") String prefix);
    
    @Query("SELECT o FROM DictOperationIcd9 o WHERE o.opName LIKE %:keyword% OR o.opCode LIKE %:keyword%")
    List<DictOperationIcd9> searchByKeyword(@Param("keyword") String keyword);
    
    boolean existsByOpCode(String opCode);
}

