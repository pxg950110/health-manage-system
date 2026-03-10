package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    
    Optional<Doctor> findByEmployeeId(String employeeId);
    
    List<Doctor> findByDepartmentId(Long departmentId);
    
    List<Doctor> findByStatus(String status);
    
    List<Doctor> findBySpecialty(String specialty);
}
