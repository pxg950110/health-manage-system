package com.health.usercenter.management.controller;

import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping("/categories")
    public ResponseEntity<List<DictTagCategory>> getAllCategories() {
        return ResponseEntity.ok(tagService.getAllCategories());
    }

    @GetMapping("/categories/tree")
    public ResponseEntity<List<DictTagCategory>> getCategoryTree() {
        return ResponseEntity.ok(tagService.getCategoryTree());
    }

    @PostMapping("/categories")
    public ResponseEntity<DictTagCategory> createCategory(@RequestBody DictTagCategory category) {
        return ResponseEntity.ok(tagService.createCategory(category));
    }

    @GetMapping
    public ResponseEntity<List<DictTag>> getAllTags() {
        return ResponseEntity.ok(tagService.getAllTags());
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<DictTag>> getTagsByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(tagService.getTagsByCategory(categoryId));
    }

    @PostMapping
    public ResponseEntity<DictTag> createTag(@RequestBody DictTag tag) {
        return ResponseEntity.ok(tagService.createTag(tag));
    }

    @GetMapping("/{tagId}/values")
    public ResponseEntity<List<DictTagValue>> getTagValues(@PathVariable Long tagId) {
        return ResponseEntity.ok(tagService.getTagValues(tagId));
    }

    @PostMapping("/{tagId}/values")
    public ResponseEntity<DictTagValue> createTagValue(
            @PathVariable Long tagId, @RequestBody DictTagValue tagValue) {
        tagValue.setTagId(tagId);
        return ResponseEntity.ok(tagService.createTagValue(tagValue));
    }

    @GetMapping("/rules")
    public ResponseEntity<List<TagRule>> getAllRules() {
        return ResponseEntity.ok(tagService.getAllRules());
    }

    @GetMapping("/rules/auto")
    public ResponseEntity<List<TagRule>> getAutoExecuteRules() {
        return ResponseEntity.ok(tagService.getAutoExecuteRules());
    }

    @PostMapping("/rules")
    public ResponseEntity<TagRule> createRule(
            @RequestBody TagRule rule,
            @RequestBody List<TagRuleCondition> conditions) {
        return ResponseEntity.ok(tagService.createRule(rule, conditions));
    }

    @PostMapping("/rules/{ruleId}/execute")
    public ResponseEntity<Void> executeRule(@PathVariable Long ruleId) {
        tagService.executeRule(ruleId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rules/execute-all")
    public ResponseEntity<Void> executeAllAutoRules() {
        tagService.executeAllAutoRules();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/patient/{empiId}/tags")
    public ResponseEntity<Void> addTagToPatient(
            @PathVariable Long empiId,
            @RequestParam Long tagId,
            @RequestParam(required = false) Long tagValueId,
            @RequestParam(defaultValue = "manual") String source) {
        tagService.addTagToPatient(empiId, tagId, tagValueId, source);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/patient/{empiId}/tags/{tagId}")
    public ResponseEntity<Void> removeTagFromPatient(
            @PathVariable Long empiId, @PathVariable Long tagId) {
        tagService.removeTagFromPatient(empiId, tagId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/patient/{empiId}/tags")
    public ResponseEntity<List<PatientTag>> getPatientTags(@PathVariable Long empiId) {
        return ResponseEntity.ok(tagService.getPatientTags(empiId));
    }

    @GetMapping("/patient/{empiId}/profile")
    public ResponseEntity<Map<String, Object>> getPatientTagProfile(@PathVariable Long empiId) {
        return ResponseEntity.ok(tagService.getPatientTagProfile(empiId));
    }

    @GetMapping("/{tagId}/count")
    public ResponseEntity<Long> countPatientsByTag(@PathVariable Long tagId) {
        return ResponseEntity.ok(tagService.countPatientsByTag(tagId));
    }
}

