package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.DiseaseLabTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseLabTestRepository extends JpaRepository<DiseaseLabTest, Long> {
    List<DiseaseLabTest> findByDiseaseId(Long diseaseId);
    List<DiseaseLabTest> findByLabTestId(Long labTestId);
}
