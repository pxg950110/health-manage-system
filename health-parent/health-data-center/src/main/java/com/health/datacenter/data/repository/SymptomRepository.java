package com.health.datacenter.data.repository;

import com.health.datacenter.data.entity.Symptom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SymptomRepository extends JpaRepository<Symptom, Long> {
    List<Symptom> findByCategory(String category);
    List<Symptom> findByBodyPart(String bodyPart);
    List<Symptom> findByNameContaining(String name);
}
