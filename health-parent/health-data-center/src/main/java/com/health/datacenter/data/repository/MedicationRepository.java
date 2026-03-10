package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.Medication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {
    List<Medication> findByCategory(String category);
    List<Medication> findByNameContaining(String name);
    List<Medication> findByIsActiveTrue();
}
