package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.TagService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private static final Logger log = LoggerFactory.getLogger(TagServiceImpl.class);

    private final DictTagCategoryRepository categoryRepository;
    private final DictTagRepository tagRepository;
    private final DictTagValueRepository tagValueRepository;
    private final TagRuleRepository ruleRepository;
    private final TagRuleConditionRepository conditionRepository;
    private final PatientTagRepository patientTagRepository;

    @Override
    public List<DictTagCategory> getAllCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrder();
    }

    @Override
    public List<DictTagCategory> getCategoryTree() {
        return categoryRepository.findByParentIdIsNullOrderBySortOrder();
    }

    @Override
    @Transactional
    public DictTagCategory createCategory(DictTagCategory category) {
        if (categoryRepository.existsByCategoryCode(category.getCategoryCode())) {
            throw new RuntimeException("分类编码已存在");
        }
        return categoryRepository.save(category);
    }

    @Override
    public List<DictTag> getTagsByCategory(Long categoryId) {
        return tagRepository.findActiveByCategoryId(categoryId);
    }

    @Override
    public List<DictTag> getAllTags() {
        return tagRepository.findByIsActiveTrueOrderBySortOrder();
    }

    @Override
    @Transactional
    public DictTag createTag(DictTag tag) {
        if (tagRepository.existsByTagCode(tag.getTagCode())) {
            throw new RuntimeException("标签编码已存在");
        }
        return tagRepository.save(tag);
    }

    @Override
    @Transactional
    public DictTagValue createTagValue(DictTagValue tagValue) {
        return tagValueRepository.save(tagValue);
    }

    @Override
    public List<DictTagValue> getTagValues(Long tagId) {
        return tagValueRepository.findActiveByTagId(tagId);
    }

    @Override
    @Transactional
    public TagRule createRule(TagRule rule, List<TagRuleCondition> conditions) {
        if (ruleRepository.existsByRuleCode(rule.getRuleCode())) {
            throw new RuntimeException("规则编码已存在");
        }
        
        TagRule savedRule = ruleRepository.save(rule);
        
        for (TagRuleCondition condition : conditions) {
            condition.setRuleId(savedRule.getId());
            conditionRepository.save(condition);
        }
        
        return savedRule;
    }

    @Override
    public List<TagRule> getAllRules() {
        return ruleRepository.findByIsActiveTrueOrderByRulePriority();
    }

    @Override
    public List<TagRule> getAutoExecuteRules() {
        return ruleRepository.findAutoExecuteRules();
    }

    @Override
    @Transactional
    public void executeRule(Long ruleId) {
        TagRule rule = ruleRepository.findById(ruleId)
            .orElseThrow(() -> new RuntimeException("规则不存在"));
        
        List<TagRuleCondition> conditions = conditionRepository.findActiveByRuleId(ruleId);
        
        log.info("执行标签规则: {}", rule.getRuleName());
    }

    @Override
    @Transactional
    public void executeAllAutoRules() {
        List<TagRule> rules = getAutoExecuteRules();
        for (TagRule rule : rules) {
            try {
                executeRule(rule.getId());
            } catch (Exception e) {
                log.error("执行规则失败: {}", rule.getRuleName(), e);
            }
        }
    }

    @Override
    @Transactional
    public void addTagToPatient(Long empiId, Long tagId, Long tagValueId, String source) {
        patientTagRepository.deactivatePreviousTags(empiId, tagId);
        
        PatientTag patientTag = new PatientTag();
        patientTag.setEmpiId(empiId);
        patientTag.setTagId(tagId);
        patientTag.setTagValueId(tagValueId);
        patientTag.setTagSource(source);
        patientTag.setIsCurrent(true);
        patientTag.setIsManual("manual".equals(source));
        patientTag.setEffectiveStart(LocalDateTime.now());
        patientTag.setConfidence(BigDecimal.valueOf(100));
        
        patientTagRepository.save(patientTag);
    }

    @Override
    @Transactional
    public void removeTagFromPatient(Long empiId, Long tagId) {
        patientTagRepository.deactivatePreviousTags(empiId, tagId);
    }

    @Override
    public List<PatientTag> getPatientTags(Long empiId) {
        return patientTagRepository.findCurrentTagsByEmpiId(empiId);
    }

    @Override
    public Map<String, Object> getPatientTagProfile(Long empiId) {
        List<PatientTag> tags = getPatientTags(empiId);
        
        Map<Long, List<PatientTag>> tagsByCategory = new HashMap<>();
        for (PatientTag tag : tags) {
            DictTag tagDef = tagRepository.findById(tag.getTagId()).orElse(null);
            if (tagDef != null) {
                Long categoryId = tagDef.getCategoryId();
                tagsByCategory.computeIfAbsent(categoryId, k -> new ArrayList<>()).add(tag);
            }
        }
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("empiId", empiId);
        profile.put("tags", tags);
        profile.put("tagsByCategory", tagsByCategory);
        profile.put("tagCount", tags.size());
        
        return profile;
    }

    @Override
    public Long countPatientsByTag(Long tagId) {
        return patientTagRepository.countPatientsByTag(tagId);
    }
}

