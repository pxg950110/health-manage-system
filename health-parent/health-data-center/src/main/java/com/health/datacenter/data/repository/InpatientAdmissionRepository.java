package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.InpatientAdmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InpatientAdmissionRepository extends JpaRepository<InpatientAdmission, Long> {
    
    List<InpatientAdmission> findByEmpiIdOrderByAdmissionDateDesc(Long empiId);
    
    Optional<InpatientAdmission> findByAdmissionNo(String admissionNo);
    
    Optional<InpatientAdmission> findByEmpiIdAndStatus(Long empiId, String status);
    
    long countByEmpiId(Long empiId);
}
