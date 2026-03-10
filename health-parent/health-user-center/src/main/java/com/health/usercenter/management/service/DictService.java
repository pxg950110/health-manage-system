package com.health.usercenter.management.service;

import com.health.usercenter.management.entity.*;

import java.util.List;
import java.util.Optional;

public interface DictService {
    
    List<DictDepartment> getAllDepartments();
    
    List<DictDepartment> getDepartmentsByParent(Long parentId);
    
    List<DictDepartment> getClinicalDepartments();
    
    DictDepartment createDepartment(DictDepartment department);
    
    DictDepartment updateDepartment(Long id, DictDepartment department);
    
    void deleteDepartment(Long id);
    
    List<DictStaff> getAllStaff();
    
    List<DictStaff> getStaffByDepartment(Long departmentId);
    
    List<DictStaff> getStaffByType(String staffType);
    
    DictStaff createStaff(DictStaff staff);
    
    DictStaff updateStaff(Long id, DictStaff staff);
    
    void deleteStaff(Long id);
    
    List<DictDiagnosisIcd10> searchDiagnosis(String keyword);
    
    List<DictDiagnosisIcd10> getDiagnosisByChapter(String chapter);
    
    List<DictDiagnosisIcd10> getChronicDiseases();
    
    Optional<DictDiagnosisIcd10> getDiagnosisByCode(String icdCode);
    
    List<DictOperationIcd9> searchOperation(String keyword);
    
    List<DictOperationIcd9> getOperationByLevel(String level);
    
    Optional<DictOperationIcd9> getOperationByCode(String opCode);
    
    List<DictExamItem> getAllExamItems();
    
    List<DictExamItem> getExamItemsByCategory(String category);
    
    List<DictExamItem> searchExamItems(String keyword);
    
    DictExamItem createExamItem(DictExamItem examItem);
    
    DictExamItem updateExamItem(Long id, DictExamItem examItem);
    
    void deleteExamItem(Long id);
    
    Optional<DictExamItem> getExamItemByCode(String examCode);
    
    List<String> getExamCategories();
    
    List<DictLabItem> getAllLabItems();
    
    List<DictLabItem> getLabItemsByCategory(String category);
    
    List<DictLabItem> searchLabItems(String keyword);
    
    DictLabItem createLabItem(DictLabItem labItem);
    
    DictLabItem updateLabItem(Long id, DictLabItem labItem);
    
    void deleteLabItem(Long id);
    
    Optional<DictLabItem> getLabItemByCode(String labCode);
    
    Optional<DictLabItem> getLabItemByLoincCode(String loincCode);
    
    List<String> getLabCategories();
    
    List<DictDrug> getAllDrugs();
    
    List<DictDrug> getDrugsByCategory(String category);
    
    List<DictDrug> searchDrugs(String keyword);
    
    DictDrug createDrug(DictDrug drug);
    
    DictDrug updateDrug(Long id, DictDrug drug);
    
    void deleteDrug(Long id);
    
    Optional<DictDrug> getDrugByCode(String drugCode);
    
    List<DictDrug> getOtcDrugs();
    
    List<DictDrug> getAntibiotics();
    
    List<String> getDrugCategories();
    
    List<AiTagModel> getAllAiModels();
    
    List<AiTagModel> getAiModelsByType(String modelType);
    
    AiTagModel createAiModel(AiTagModel model);
    
    AiTagModel updateAiModel(Long id, AiTagModel model);
    
    void deleteAiModel(Long id);
    
    Optional<AiTagModel> getAiModelByCode(String modelCode);
    
    List<AiTagTask> getAiTasksByModel(Long modelId);
    
    List<AiTagTask> getPendingAiTasks();
    
    AiTagTask createAiTask(AiTagTask task);
    
    AiTagTask updateAiTaskStatus(Long id, String status);
    
    void cancelAiTask(Long id);
}

