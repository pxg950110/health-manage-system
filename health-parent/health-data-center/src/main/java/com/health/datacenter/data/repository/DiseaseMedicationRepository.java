package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.DiseaseMedication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseMedicationRepository extends JpaRepository<DiseaseMedication, Long> {
    List<DiseaseMedication> findByDiseaseId(Long diseaseId);
    List<DiseaseMedication> findByMedicationId(Long medicationId);
}
