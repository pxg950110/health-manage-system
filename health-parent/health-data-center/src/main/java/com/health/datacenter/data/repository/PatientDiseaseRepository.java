package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.PatientDisease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientDiseaseRepository extends JpaRepository<PatientDisease, Long> {
    List<PatientDisease> findByUserId(Long userId);
    List<PatientDisease> findByUserIdOrderByDiagnosisDateDesc(Long userId);
    List<PatientDisease> findByUserIdAndIsActiveTrue(Long userId);
    List<PatientDisease> findByDiseaseId(Long diseaseId);
    List<PatientDisease> findByAssignedDoctorIdIsNullAndIsActiveTrue();
    Long countByAssignedDoctorId(Long doctorId);
}
