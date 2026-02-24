package com.health.health.repository;

import com.health.health.entity.LabTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabTestRepository extends JpaRepository<LabTest, Long> {
    List<LabTest> findByCategory(String category);
    Optional<LabTest> findByCode(String code);
    List<LabTest> findByIsActiveTrue();
    List<LabTest> findByNameContaining(String name);
}
