package com.health.datacenter.questionnaire.repository;

import com.health.datacenter.questionnaire.entity.QuestionnaireQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionnaireQuestionRepository extends JpaRepository<QuestionnaireQuestion, Long> {

    List<QuestionnaireQuestion> findByTemplateIdOrderByOrderNumAsc(Long templateId);

    List<QuestionnaireQuestion> findByTemplateId(Long templateId);

    void deleteByTemplateId(Long templateId);

    long countByTemplateId(Long templateId);
}
