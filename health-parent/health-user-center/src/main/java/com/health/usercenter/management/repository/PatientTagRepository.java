package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.PatientTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientTagRepository extends JpaRepository<PatientTag, Long> {
    
    List<PatientTag> findByEmpiId(Long empiId);
    
    List<PatientTag> findByEmpiIdAndIsCurrentTrue(Long empiId);
    
    Optional<PatientTag> findByEmpiIdAndTagIdAndIsCurrentTrue(Long empiId, Long tagId);
    
    List<PatientTag> findByTagId(Long tagId);
    
    List<PatientTag> findByTagIdAndTagValueId(Long tagId, Long tagValueId);
    
    @Query("SELECT pt FROM PatientTag pt WHERE pt.empiId = :empiId AND pt.isCurrent = true AND pt.effectiveEnd IS NULL OR pt.effectiveEnd > CURRENT_TIMESTAMP")
    List<PatientTag> findCurrentTagsByEmpiId(@Param("empiId") Long empiId);
    
    @Modifying
    @Query("UPDATE PatientTag pt SET pt.isCurrent = false WHERE pt.empiId = :empiId AND pt.tagId = :tagId")
    void deactivatePreviousTags(@Param("empiId") Long empiId, @Param("tagId") Long tagId);
    
    @Query("SELECT COUNT(DISTINCT pt.empiId) FROM PatientTag pt WHERE pt.tagId = :tagId AND pt.isCurrent = true")
    Long countPatientsByTag(@Param("tagId") Long tagId);
}

