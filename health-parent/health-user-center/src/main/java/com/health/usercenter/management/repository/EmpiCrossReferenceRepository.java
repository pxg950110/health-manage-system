package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.EmpiCrossReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpiCrossReferenceRepository extends JpaRepository<EmpiCrossReference, Long> {
    
    List<EmpiCrossReference> findByEmpiId(Long empiId);
    
    List<EmpiCrossReference> findByEmpiIdAndIsActiveTrue(Long empiId);
    
    Optional<EmpiCrossReference> findBySourceSystemAndSourcePatientId(String sourceSystem, String sourcePatientId);
    
    @Query("SELECT e FROM EmpiCrossReference e WHERE e.sourceSystem = :sourceSystem AND e.sourcePatientId = :sourcePatientId AND e.isActive = true")
    Optional<EmpiCrossReference> findActiveBySourceSystemAndSourcePatientId(@Param("sourceSystem") String sourceSystem, @Param("sourcePatientId") String sourcePatientId);
    
    @Query("SELECT COUNT(e) FROM EmpiCrossReference e WHERE e.empiId = :empiId AND e.isActive = true")
    int countActiveSourcesByEmpiId(@Param("empiId") Long empiId);
    
    boolean existsBySourceSystemAndSourcePatientId(String sourceSystem, String sourcePatientId);
}

