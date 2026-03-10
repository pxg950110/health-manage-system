package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.AiTagModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiTagModelRepository extends JpaRepository<AiTagModel, Long> {
    
    Optional<AiTagModel> findByModelCode(String modelCode);
    
    List<AiTagModel> findByModelType(String modelType);
    
    List<AiTagModel> findByTagId(Long tagId);
    
    List<AiTagModel> findByIsActiveTrue();
    
    @Query("SELECT m FROM AiTagModel m WHERE m.algorithm = :algorithm AND m.isActive = true")
    List<AiTagModel> findByAlgorithm(@Param("algorithm") String algorithm);
    
    boolean existsByModelCode(String modelCode);
}

