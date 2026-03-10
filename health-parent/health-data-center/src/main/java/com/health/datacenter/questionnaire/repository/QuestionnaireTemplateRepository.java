package com.health.datacenter.questionnaire.repository;

import com.health.datacenter.questionnaire.entity.QuestionnaireTemplate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionnaireTemplateRepository extends JpaRepository<QuestionnaireTemplate, Long> {
    List<QuestionnaireTemplate> findByDiseaseType(String diseaseType);
    List<QuestionnaireTemplate> findByDiseaseTypeAndIsActive(String diseaseType, Integer isActive);
    List<QuestionnaireTemplate> findByIsActive(Integer isActive);
    List<QuestionnaireTemplate> findByIsActive(Integer isActive, Sort sort);
    List<QuestionnaireTemplate> findByTitleOrderByCreatedAtDesc(String title);
    List<QuestionnaireTemplate> findByCategory(String category);
    List<QuestionnaireTemplate> findByCategoryAndIsActive(String category, Integer isActive);
    Optional<QuestionnaireTemplate> findByIdAndIsActive(Long id, Integer isActive);
}
