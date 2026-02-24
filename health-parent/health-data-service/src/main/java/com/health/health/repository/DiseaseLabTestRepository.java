package com.health.health.repository;

import com.health.health.entity.DiseaseLabTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseLabTestRepository extends JpaRepository<DiseaseLabTest, Long> {
    List<DiseaseLabTest> findByDiseaseId(Long diseaseId);
    List<DiseaseLabTest> findByLabTestId(Long labTestId);
}
