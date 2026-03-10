package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.HealthExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthExamRepository extends JpaRepository<HealthExam, Long> {
    
    List<HealthExam> findByEmpiIdOrderByExamDateDesc(Long empiId);
    
    Optional<HealthExam> findByExamNo(String examNo);
    
    List<HealthExam> findByEmpiIdAndStatus(Long empiId, String status);
    
    long countByEmpiId(Long empiId);
}
