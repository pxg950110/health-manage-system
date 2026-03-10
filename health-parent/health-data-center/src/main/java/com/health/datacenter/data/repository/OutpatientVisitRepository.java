package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.OutpatientVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OutpatientVisitRepository extends JpaRepository<OutpatientVisit, Long> {
    
    List<OutpatientVisit> findByEmpiIdOrderByVisitDateDesc(Long empiId);
    
    Optional<OutpatientVisit> findByVisitNo(String visitNo);
    
    List<OutpatientVisit> findByEmpiIdAndDeptId(Long empiId, Long deptId);
    
    long countByEmpiId(Long empiId);
}
