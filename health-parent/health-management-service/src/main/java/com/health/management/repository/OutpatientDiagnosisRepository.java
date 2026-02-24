package com.health.management.repository;

import com.health.management.entity.OutpatientDiagnosis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutpatientDiagnosisRepository extends JpaRepository<OutpatientDiagnosis, Long> {
    
    List<OutpatientDiagnosis> findByVisitId(Long visitId);
    
    @Query("SELECT d FROM OutpatientDiagnosis d WHERE d.visitId = :visitId AND d.isMain = true")
    OutpatientDiagnosis findMainDiagnosisByVisitId(@Param("visitId") Long visitId);
    
    @Query("SELECT d FROM OutpatientDiagnosis d WHERE d.icdCode = :icdCode")
    List<OutpatientDiagnosis> findByIcdCode(@Param("icdCode") String icdCode);
}
