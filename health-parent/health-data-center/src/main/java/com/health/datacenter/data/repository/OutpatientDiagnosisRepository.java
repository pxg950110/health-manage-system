package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.OutpatientDiagnosis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OutpatientDiagnosisRepository extends JpaRepository<OutpatientDiagnosis, Long> {
    
    List<OutpatientDiagnosis> findByVisitId(Long visitId);
    
    List<OutpatientDiagnosis> findByVisitIdAndIsMainTrue(Long visitId);
    
    void deleteByVisitId(Long visitId);
}
