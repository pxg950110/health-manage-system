package com.health.usercenter.management.repository;

import com.health.usercenter.management.entity.EmpiMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpiMasterRepository extends JpaRepository<EmpiMaster, Long> {
    
    Optional<EmpiMaster> findByEmpiId(String empiId);
    
    Optional<EmpiMaster> findByIdCardHash(String idCardHash);
    
    Optional<EmpiMaster> findByPhoneHash(String phoneHash);
    
    @Query("SELECT e FROM EmpiMaster e WHERE e.idCardHash = :idCardHash AND e.isActive = true")
    Optional<EmpiMaster> findActiveByIdCardHash(@Param("idCardHash") String idCardHash);
    
    @Query("SELECT e FROM EmpiMaster e WHERE e.phoneHash = :phoneHash AND e.isActive = true")
    Optional<EmpiMaster> findActiveByPhoneHash(@Param("phoneHash") String phoneHash);
    
    @Query("SELECT e FROM EmpiMaster e WHERE e.name = :name AND e.gender = :gender AND e.birthDate = :birthDate AND e.isActive = true")
    List<EmpiMaster> findByNameAndGenderAndBirthDate(@Param("name") String name, @Param("gender") String gender, @Param("birthDate") java.time.LocalDate birthDate);
    
    @Query("SELECT e FROM EmpiMaster e WHERE e.mergeStatus = 'merged' AND e.masterId = :masterId")
    List<EmpiMaster> findMergedRecordsByMasterId(@Param("masterId") Long masterId);
    
    boolean existsByIdCardHash(String idCardHash);
    
    boolean existsByPhoneHash(String phoneHash);
}

