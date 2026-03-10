package com.health.intelligence.knowledge.repository;

import com.health.intelligence.knowledge.entity.PatientNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 患者节点Repository
 */
@Repository
public interface PatientNodeRepository extends Neo4jRepository<PatientNode, Long> {

    /**
     * 根据患者ID查找
     */
    Optional<PatientNode> findByPatientId(Long patientId);

    /**
     * 根据姓名查找患者
     */
    List<PatientNode> findByNameContaining(String name);

    /**
     * 查找指定年龄范围的患者
     */
    @Query("MATCH (p:Patient) WHERE p.age >= $minAge AND p.age <= $maxAge RETURN p")
    List<PatientNode> findByAgeRange(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);

    /**
     * 查找有特定疾病的患者
     */
    @Query("MATCH (p:Patient)-[:HAS_DISEASE]->(d:Disease) WHERE d.name CONTAINS $diseaseName RETURN p")
    List<PatientNode> findByDiseaseName(@Param("diseaseName") String diseaseName);

    /**
     * 查找正在服用特定药物的患者
     */
    @Query("MATCH (p:Patient)-[:TAKES_MEDICATION]->(m:Medication) WHERE m.generic_name CONTAINS $medicationName RETURN p")
    List<PatientNode> findByMedicationName(@Param("medicationName") String medicationName);

    /**
     * 查找有特定症状的患者
     */
    @Query("MATCH (p:Patient)-[:HAS_SYMPTOM]->(s:Symptom) WHERE s.name CONTAINS $symptomName RETURN p")
    List<PatientNode> findBySymptomName(@Param("symptomName") String symptomName);

    /**
     * 查找患者的所有关联疾病
     */
    @Query("MATCH (p:Patient)-[:HAS_DISEASE]->(d:Disease) WHERE p.patient_id = $patientId RETURN d")
    List<?> findDiseasesByPatientId(@Param("patientId") Long patientId);

    /**
     * 查找患者的所有用药
     */
    @Query("MATCH (p:Patient)-[:TAKES_MEDICATION]->(m:Medication) WHERE p.patient_id = $patientId RETURN m")
    List<?> findMedicationsByPatientId(@Param("patientId") Long patientId);

    /**
     * 查找患者的所有症状
     */
    @Query("MATCH (p:Patient)-[:HAS_SYMPTOM]->(s:Symptom) WHERE p.patient_id = $patientId RETURN s")
    List<?> findSymptomsByPatientId(@Param("patientId") Long patientId);

    /**
     * 统计患者总数
     */
    @Query("MATCH (p:Patient) RETURN count(p)")
    Long countPatients();
}
