package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.*;

import java.util.List;
import java.util.Map;

public interface TagService {
    
    List<DictTagCategory> getAllCategories();
    
    List<DictTagCategory> getCategoryTree();
    
    DictTagCategory createCategory(DictTagCategory category);
    
    List<DictTag> getTagsByCategory(Long categoryId);
    
    List<DictTag> getAllTags();
    
    DictTag createTag(DictTag tag);
    
    DictTagValue createTagValue(DictTagValue tagValue);
    
    List<DictTagValue> getTagValues(Long tagId);
    
    TagRule createRule(TagRule rule, List<TagRuleCondition> conditions);
    
    List<TagRule> getAllRules();
    
    List<TagRule> getAutoExecuteRules();
    
    void executeRule(Long ruleId);
    
    void executeAllAutoRules();
    
    void addTagToPatient(Long empiId, Long tagId, Long tagValueId, String source);
    
    void removeTagFromPatient(Long empiId, Long tagId);
    
    List<PatientTag> getPatientTags(Long empiId);
    
    Map<String, Object> getPatientTagProfile(Long empiId);
    
    Long countPatientsByTag(Long tagId);
}

