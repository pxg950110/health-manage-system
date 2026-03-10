package com.health.usercenter.management.controller;

import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    @GetMapping("/departments")
    public ResponseEntity<List<DictDepartment>> getAllDepartments() {
        return ResponseEntity.ok(dictService.getAllDepartments());
    }

    @GetMapping("/departments/tree")
    public ResponseEntity<List<DictDepartment>> getDepartmentTree(
            @RequestParam(required = false) Long parentId) {
        return ResponseEntity.ok(dictService.getDepartmentsByParent(parentId));
    }

    @GetMapping("/departments/clinical")
    public ResponseEntity<List<DictDepartment>> getClinicalDepartments() {
        return ResponseEntity.ok(dictService.getClinicalDepartments());
    }

    @PostMapping("/departments")
    public ResponseEntity<DictDepartment> createDepartment(@RequestBody DictDepartment department) {
        return ResponseEntity.ok(dictService.createDepartment(department));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<DictDepartment> updateDepartment(
            @PathVariable Long id, @RequestBody DictDepartment department) {
        return ResponseEntity.ok(dictService.updateDepartment(id, department));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        dictService.deleteDepartment(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/staff")
    public ResponseEntity<List<DictStaff>> getAllStaff() {
        return ResponseEntity.ok(dictService.getAllStaff());
    }

    @GetMapping("/staff/department/{departmentId}")
    public ResponseEntity<List<DictStaff>> getStaffByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(dictService.getStaffByDepartment(departmentId));
    }

    @GetMapping("/staff/type/{staffType}")
    public ResponseEntity<List<DictStaff>> getStaffByType(@PathVariable String staffType) {
        return ResponseEntity.ok(dictService.getStaffByType(staffType));
    }

    @PostMapping("/staff")
    public ResponseEntity<DictStaff> createStaff(@RequestBody DictStaff staff) {
        return ResponseEntity.ok(dictService.createStaff(staff));
    }

    @PutMapping("/staff/{id}")
    public ResponseEntity<DictStaff> updateStaff(@PathVariable Long id, @RequestBody DictStaff staff) {
        return ResponseEntity.ok(dictService.updateStaff(id, staff));
    }

    @DeleteMapping("/staff/{id}")
    public ResponseEntity<Void> deleteStaff(@PathVariable Long id) {
        dictService.deleteStaff(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/diagnosis/search")
    public ResponseEntity<List<DictDiagnosisIcd10>> searchDiagnosis(@RequestParam String keyword) {
        return ResponseEntity.ok(dictService.searchDiagnosis(keyword));
    }

    @GetMapping("/diagnosis/chapter/{chapter}")
    public ResponseEntity<List<DictDiagnosisIcd10>> getDiagnosisByChapter(@PathVariable String chapter) {
        return ResponseEntity.ok(dictService.getDiagnosisByChapter(chapter));
    }

    @GetMapping("/diagnosis/chronic")
    public ResponseEntity<List<DictDiagnosisIcd10>> getChronicDiseases() {
        return ResponseEntity.ok(dictService.getChronicDiseases());
    }

    @GetMapping("/diagnosis/{icdCode}")
    public ResponseEntity<DictDiagnosisIcd10> getDiagnosisByCode(@PathVariable String icdCode) {
        return dictService.getDiagnosisByCode(icdCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/operation/search")
    public ResponseEntity<List<DictOperationIcd9>> searchOperation(@RequestParam String keyword) {
        return ResponseEntity.ok(dictService.searchOperation(keyword));
    }

    @GetMapping("/operation/level/{level}")
    public ResponseEntity<List<DictOperationIcd9>> getOperationByLevel(@PathVariable String level) {
        return ResponseEntity.ok(dictService.getOperationByLevel(level));
    }

    @GetMapping("/operation/{opCode}")
    public ResponseEntity<DictOperationIcd9> getOperationByCode(@PathVariable String opCode) {
        return dictService.getOperationByCode(opCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/exam")
    public ResponseEntity<List<DictExamItem>> getAllExamItems() {
        return ResponseEntity.ok(dictService.getAllExamItems());
    }

    @GetMapping("/exam/category/{category}")
    public ResponseEntity<List<DictExamItem>> getExamItemsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(dictService.getExamItemsByCategory(category));
    }

    @GetMapping("/exam/search")
    public ResponseEntity<List<DictExamItem>> searchExamItems(@RequestParam String keyword) {
        return ResponseEntity.ok(dictService.searchExamItems(keyword));
    }

    @GetMapping("/exam/categories")
    public ResponseEntity<List<String>> getExamCategories() {
        return ResponseEntity.ok(dictService.getExamCategories());
    }

    @PostMapping("/exam")
    public ResponseEntity<DictExamItem> createExamItem(@RequestBody DictExamItem examItem) {
        return ResponseEntity.ok(dictService.createExamItem(examItem));
    }

    @PutMapping("/exam/{id}")
    public ResponseEntity<DictExamItem> updateExamItem(@PathVariable Long id, @RequestBody DictExamItem examItem) {
        return ResponseEntity.ok(dictService.updateExamItem(id, examItem));
    }

    @DeleteMapping("/exam/{id}")
    public ResponseEntity<Void> deleteExamItem(@PathVariable Long id) {
        dictService.deleteExamItem(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/exam/code/{examCode}")
    public ResponseEntity<DictExamItem> getExamItemByCode(@PathVariable String examCode) {
        return dictService.getExamItemByCode(examCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/lab")
    public ResponseEntity<List<DictLabItem>> getAllLabItems() {
        return ResponseEntity.ok(dictService.getAllLabItems());
    }

    @GetMapping("/lab/category/{category}")
    public ResponseEntity<List<DictLabItem>> getLabItemsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(dictService.getLabItemsByCategory(category));
    }

    @GetMapping("/lab/search")
    public ResponseEntity<List<DictLabItem>> searchLabItems(@RequestParam String keyword) {
        return ResponseEntity.ok(dictService.searchLabItems(keyword));
    }

    @GetMapping("/lab/categories")
    public ResponseEntity<List<String>> getLabCategories() {
        return ResponseEntity.ok(dictService.getLabCategories());
    }

    @PostMapping("/lab")
    public ResponseEntity<DictLabItem> createLabItem(@RequestBody DictLabItem labItem) {
        return ResponseEntity.ok(dictService.createLabItem(labItem));
    }

    @PutMapping("/lab/{id}")
    public ResponseEntity<DictLabItem> updateLabItem(@PathVariable Long id, @RequestBody DictLabItem labItem) {
        return ResponseEntity.ok(dictService.updateLabItem(id, labItem));
    }

    @DeleteMapping("/lab/{id}")
    public ResponseEntity<Void> deleteLabItem(@PathVariable Long id) {
        dictService.deleteLabItem(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/lab/code/{labCode}")
    public ResponseEntity<DictLabItem> getLabItemByCode(@PathVariable String labCode) {
        return dictService.getLabItemByCode(labCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/lab/loinc/{loincCode}")
    public ResponseEntity<DictLabItem> getLabItemByLoincCode(@PathVariable String loincCode) {
        return dictService.getLabItemByLoincCode(loincCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/drug")
    public ResponseEntity<List<DictDrug>> getAllDrugs() {
        return ResponseEntity.ok(dictService.getAllDrugs());
    }

    @GetMapping("/drug/category/{category}")
    public ResponseEntity<List<DictDrug>> getDrugsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(dictService.getDrugsByCategory(category));
    }

    @GetMapping("/drug/search")
    public ResponseEntity<List<DictDrug>> searchDrugs(@RequestParam String keyword) {
        return ResponseEntity.ok(dictService.searchDrugs(keyword));
    }

    @GetMapping("/drug/categories")
    public ResponseEntity<List<String>> getDrugCategories() {
        return ResponseEntity.ok(dictService.getDrugCategories());
    }

    @GetMapping("/drug/otc")
    public ResponseEntity<List<DictDrug>> getOtcDrugs() {
        return ResponseEntity.ok(dictService.getOtcDrugs());
    }

    @GetMapping("/drug/antibiotics")
    public ResponseEntity<List<DictDrug>> getAntibiotics() {
        return ResponseEntity.ok(dictService.getAntibiotics());
    }

    @PostMapping("/drug")
    public ResponseEntity<DictDrug> createDrug(@RequestBody DictDrug drug) {
        return ResponseEntity.ok(dictService.createDrug(drug));
    }

    @PutMapping("/drug/{id}")
    public ResponseEntity<DictDrug> updateDrug(@PathVariable Long id, @RequestBody DictDrug drug) {
        return ResponseEntity.ok(dictService.updateDrug(id, drug));
    }

    @DeleteMapping("/drug/{id}")
    public ResponseEntity<Void> deleteDrug(@PathVariable Long id) {
        dictService.deleteDrug(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/drug/code/{drugCode}")
    public ResponseEntity<DictDrug> getDrugByCode(@PathVariable String drugCode) {
        return dictService.getDrugByCode(drugCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ai-model")
    public ResponseEntity<List<AiTagModel>> getAllAiModels() {
        return ResponseEntity.ok(dictService.getAllAiModels());
    }

    @GetMapping("/ai-model/type/{modelType}")
    public ResponseEntity<List<AiTagModel>> getAiModelsByType(@PathVariable String modelType) {
        return ResponseEntity.ok(dictService.getAiModelsByType(modelType));
    }

    @PostMapping("/ai-model")
    public ResponseEntity<AiTagModel> createAiModel(@RequestBody AiTagModel model) {
        return ResponseEntity.ok(dictService.createAiModel(model));
    }

    @PutMapping("/ai-model/{id}")
    public ResponseEntity<AiTagModel> updateAiModel(@PathVariable Long id, @RequestBody AiTagModel model) {
        return ResponseEntity.ok(dictService.updateAiModel(id, model));
    }

    @DeleteMapping("/ai-model/{id}")
    public ResponseEntity<Void> deleteAiModel(@PathVariable Long id) {
        dictService.deleteAiModel(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/ai-model/code/{modelCode}")
    public ResponseEntity<AiTagModel> getAiModelByCode(@PathVariable String modelCode) {
        return dictService.getAiModelByCode(modelCode)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ai-task/model/{modelId}")
    public ResponseEntity<List<AiTagTask>> getAiTasksByModel(@PathVariable Long modelId) {
        return ResponseEntity.ok(dictService.getAiTasksByModel(modelId));
    }

    @GetMapping("/ai-task/pending")
    public ResponseEntity<List<AiTagTask>> getPendingAiTasks() {
        return ResponseEntity.ok(dictService.getPendingAiTasks());
    }

    @PostMapping("/ai-task")
    public ResponseEntity<AiTagTask> createAiTask(@RequestBody AiTagTask task) {
        return ResponseEntity.ok(dictService.createAiTask(task));
    }

    @PutMapping("/ai-task/{id}/status")
    public ResponseEntity<AiTagTask> updateAiTaskStatus(
            @PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(dictService.updateAiTaskStatus(id, status));
    }

    @PostMapping("/ai-task/{id}/cancel")
    public ResponseEntity<Void> cancelAiTask(@PathVariable Long id) {
        dictService.cancelAiTask(id);
        return ResponseEntity.ok().build();
    }
}

