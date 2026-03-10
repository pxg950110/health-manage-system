package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.entity.*;
import com.health.usercenter.management.repository.*;
import com.health.usercenter.management.service.DictService;
import com.health.usercenter.management.service.IcdCodeMatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private final DictDepartmentRepository departmentRepository;
    private final DictStaffRepository staffRepository;
    private final DictDiagnosisIcd10Repository diagnosisRepository;
    private final DictOperationIcd9Repository operationRepository;
    private final DictExamItemRepository examItemRepository;
    private final DictLabItemRepository labItemRepository;
    private final DictDrugRepository drugRepository;
    private final AiTagModelRepository aiModelRepository;
    private final AiTagTaskRepository aiTaskRepository;
    private final IcdCodeMatcher icdCodeMatcher;

    @Override
    public List<DictDepartment> getAllDepartments() {
        return departmentRepository.findByIsActiveTrueOrderBySortOrder();
    }

    @Override
    public List<DictDepartment> getDepartmentsByParent(Long parentId) {
        if (parentId == null) {
            return departmentRepository.findByParentIdIsNullOrderBySortOrder();
        }
        return departmentRepository.findByParentIdOrderBySortOrder(parentId);
    }

    @Override
    public List<DictDepartment> getClinicalDepartments() {
        return departmentRepository.findClinicalDepartments();
    }

    @Override
    @Transactional
    public DictDepartment createDepartment(DictDepartment department) {
        if (departmentRepository.existsByDeptCode(department.getDeptCode())) {
            throw new RuntimeException("科室编码已存在");
        }
        return departmentRepository.save(department);
    }

    @Override
    @Transactional
    public DictDepartment updateDepartment(Long id, DictDepartment department) {
        DictDepartment existing = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("科室不存在"));
        
        existing.setDeptName(department.getDeptName());
        existing.setDeptAlias(department.getDeptAlias());
        existing.setDeptType(department.getDeptType());
        existing.setDeptCategory(department.getDeptCategory());
        existing.setLocation(department.getLocation());
        existing.setPhone(department.getPhone());
        existing.setIntroduction(department.getIntroduction());
        existing.setSortOrder(department.getSortOrder());
        
        return departmentRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        DictDepartment department = departmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("科室不存在"));
        
        if (department.getIsSystem()) {
            throw new RuntimeException("系统内置科室不能删除");
        }
        
        department.setIsActive(false);
        departmentRepository.save(department);
    }

    @Override
    public List<DictStaff> getAllStaff() {
        return staffRepository.findByIsActiveTrue();
    }

    @Override
    public List<DictStaff> getStaffByDepartment(Long departmentId) {
        return staffRepository.findActiveByDepartmentId(departmentId);
    }

    @Override
    public List<DictStaff> getStaffByType(String staffType) {
        return staffRepository.findActiveByStaffType(staffType);
    }

    @Override
    @Transactional
    public DictStaff createStaff(DictStaff staff) {
        if (staffRepository.existsByStaffCode(staff.getStaffCode())) {
            throw new RuntimeException("工号已存在");
        }
        return staffRepository.save(staff);
    }

    @Override
    @Transactional
    public DictStaff updateStaff(Long id, DictStaff staff) {
        DictStaff existing = staffRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("员工不存在"));
        
        existing.setName(staff.getName());
        existing.setPhone(staff.getPhone());
        existing.setEmail(staff.getEmail());
        existing.setDepartmentId(staff.getDepartmentId());
        existing.setPosition(staff.getPosition());
        existing.setTitle(staff.getTitle());
        existing.setSpecialty(staff.getSpecialty());
        existing.setIntroduction(staff.getIntroduction());
        existing.setIsExpert(staff.getIsExpert());
        
        return staffRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteStaff(Long id) {
        DictStaff staff = staffRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("员工不存在"));
        
        staff.setIsActive(false);
        staffRepository.save(staff);
    }

    @Override
    public List<DictDiagnosisIcd10> searchDiagnosis(String keyword) {
        return diagnosisRepository.searchByKeyword(keyword);
    }

    @Override
    public List<DictDiagnosisIcd10> getDiagnosisByChapter(String chapter) {
        return diagnosisRepository.findByChapterOrderByCode(chapter);
    }

    @Override
    public List<DictDiagnosisIcd10> getChronicDiseases() {
        // 使用 IcdCodeMatcher 匹配慢性病编码
        List<DictDiagnosisIcd10> allDiagnoses = diagnosisRepository.findAll();
        return allDiagnoses.stream()
                .filter(d -> icdCodeMatcher.isChronicDisease(d.getIcdCode()))
                .toList();
    }

    @Override
    public Optional<DictDiagnosisIcd10> getDiagnosisByCode(String icdCode) {
        return diagnosisRepository.findByIcdCode(icdCode);
    }

    @Override
    public List<DictOperationIcd9> searchOperation(String keyword) {
        return operationRepository.searchByKeyword(keyword);
    }

    @Override
    public List<DictOperationIcd9> getOperationByLevel(String level) {
        return operationRepository.findByOpLevel(level);
    }

    @Override
    public Optional<DictOperationIcd9> getOperationByCode(String opCode) {
        return operationRepository.findByOpCode(opCode);
    }

    @Override
    public List<DictExamItem> getAllExamItems() {
        return examItemRepository.findByIsActiveTrue();
    }

    @Override
    public List<DictExamItem> getExamItemsByCategory(String category) {
        return examItemRepository.findActiveByCategory(category);
    }

    @Override
    public List<DictExamItem> searchExamItems(String keyword) {
        return examItemRepository.searchByKeyword(keyword);
    }

    @Override
    @Transactional
    public DictExamItem createExamItem(DictExamItem examItem) {
        if (examItemRepository.existsByExamCode(examItem.getExamCode())) {
            throw new RuntimeException("检查编码已存在");
        }
        return examItemRepository.save(examItem);
    }

    @Override
    @Transactional
    public DictExamItem updateExamItem(Long id, DictExamItem examItem) {
        DictExamItem existing = examItemRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("检查项目不存在"));
        
        existing.setExamName(examItem.getExamName());
        existing.setExamNameEn(examItem.getExamNameEn());
        existing.setExamCategory(examItem.getExamCategory());
        existing.setExamSubcategory(examItem.getExamSubcategory());
        existing.setExamPart(examItem.getExamPart());
        existing.setExamMethod(examItem.getExamMethod());
        existing.setPrice(examItem.getPrice());
        existing.setReportTemplate(examItem.getReportTemplate());
        existing.setRequiredPreparation(examItem.getRequiredPreparation());
        existing.setContraindication(examItem.getContraindication());
        existing.setClinicalSignificance(examItem.getClinicalSignificance());
        
        return examItemRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteExamItem(Long id) {
        DictExamItem examItem = examItemRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("检查项目不存在"));
        
        examItem.setIsActive(false);
        examItemRepository.save(examItem);
    }

    @Override
    public Optional<DictExamItem> getExamItemByCode(String examCode) {
        return examItemRepository.findByExamCode(examCode);
    }

    @Override
    public List<String> getExamCategories() {
        return examItemRepository.findAllCategories();
    }

    @Override
    public List<DictLabItem> getAllLabItems() {
        return labItemRepository.findByIsActiveTrue();
    }

    @Override
    public List<DictLabItem> getLabItemsByCategory(String category) {
        return labItemRepository.findActiveByCategory(category);
    }

    @Override
    public List<DictLabItem> searchLabItems(String keyword) {
        return labItemRepository.searchByKeyword(keyword);
    }

    @Override
    @Transactional
    public DictLabItem createLabItem(DictLabItem labItem) {
        if (labItemRepository.existsByLabCode(labItem.getLabCode())) {
            throw new RuntimeException("检验编码已存在");
        }
        return labItemRepository.save(labItem);
    }

    @Override
    @Transactional
    public DictLabItem updateLabItem(Long id, DictLabItem labItem) {
        DictLabItem existing = labItemRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("检验项目不存在"));
        
        existing.setLabName(labItem.getLabName());
        existing.setLabNameEn(labItem.getLabNameEn());
        existing.setLabCategory(labItem.getLabCategory());
        existing.setLabSubcategory(labItem.getLabSubcategory());
        existing.setSpecimenType(labItem.getSpecimenType());
        existing.setSpecimenVolume(labItem.getSpecimenVolume());
        existing.setContainerType(labItem.getContainerType());
        existing.setStorageCondition(labItem.getStorageCondition());
        existing.setTestMethod(labItem.getTestMethod());
        existing.setUnit(labItem.getUnit());
        existing.setRefRangeMale(labItem.getRefRangeMale());
        existing.setRefRangeFemale(labItem.getRefRangeFemale());
        existing.setRefRangeChild(labItem.getRefRangeChild());
        existing.setPanicLow(labItem.getPanicLow());
        existing.setPanicHigh(labItem.getPanicHigh());
        existing.setPrice(labItem.getPrice());
        existing.setTat(labItem.getTat());
        existing.setClinicalSignificance(labItem.getClinicalSignificance());
        
        return labItemRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteLabItem(Long id) {
        DictLabItem labItem = labItemRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("检验项目不存在"));
        
        labItem.setIsActive(false);
        labItemRepository.save(labItem);
    }

    @Override
    public Optional<DictLabItem> getLabItemByCode(String labCode) {
        return labItemRepository.findByLabCode(labCode);
    }

    @Override
    public Optional<DictLabItem> getLabItemByLoincCode(String loincCode) {
        return labItemRepository.findByLoincCode(loincCode);
    }

    @Override
    public List<String> getLabCategories() {
        return labItemRepository.findAllCategories();
    }

    @Override
    public List<DictDrug> getAllDrugs() {
        return drugRepository.findByIsActiveTrue();
    }

    @Override
    public List<DictDrug> getDrugsByCategory(String category) {
        return drugRepository.findActiveByCategory(category);
    }

    @Override
    public List<DictDrug> searchDrugs(String keyword) {
        return drugRepository.searchByKeyword(keyword);
    }

    @Override
    @Transactional
    public DictDrug createDrug(DictDrug drug) {
        if (drugRepository.existsByDrugCode(drug.getDrugCode())) {
            throw new RuntimeException("药品编码已存在");
        }
        return drugRepository.save(drug);
    }

    @Override
    @Transactional
    public DictDrug updateDrug(Long id, DictDrug drug) {
        DictDrug existing = drugRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("药品不存在"));
        
        existing.setDrugName(drug.getDrugName());
        existing.setDrugNameEn(drug.getDrugNameEn());
        existing.setGenericName(drug.getGenericName());
        existing.setTradeName(drug.getTradeName());
        existing.setDrugForm(drug.getDrugForm());
        existing.setSpecification(drug.getSpecification());
        existing.setUnit(drug.getUnit());
        existing.setDrugCategory(drug.getDrugCategory());
        existing.setDrugType(drug.getDrugType());
        existing.setAtcCode(drug.getAtcCode());
        existing.setPharmacology(drug.getPharmacology());
        existing.setIndication(drug.getIndication());
        existing.setContraindication(drug.getContraindication());
        existing.setAdverseReaction(drug.getAdverseReaction());
        existing.setDosageForm(drug.getDosageForm());
        existing.setStorageCondition(drug.getStorageCondition());
        existing.setManufacturer(drug.getManufacturer());
        existing.setApprovalNo(drug.getApprovalNo());
        existing.setIsOtc(drug.getIsOtc());
        existing.setIsPrescription(drug.getIsPrescription());
        existing.setIsNarcotic(drug.getIsNarcotic());
        existing.setIsPsychotropic(drug.getIsPsychotropic());
        existing.setIsAntibiotic(drug.getIsAntibiotic());
        existing.setPrice(drug.getPrice());
        
        return drugRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteDrug(Long id) {
        DictDrug drug = drugRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("药品不存在"));
        
        drug.setIsActive(false);
        drugRepository.save(drug);
    }

    @Override
    public Optional<DictDrug> getDrugByCode(String drugCode) {
        return drugRepository.findByDrugCode(drugCode);
    }

    @Override
    public List<DictDrug> getOtcDrugs() {
        return drugRepository.findOtcDrugs();
    }

    @Override
    public List<DictDrug> getAntibiotics() {
        return drugRepository.findAntibiotics();
    }

    @Override
    public List<String> getDrugCategories() {
        return drugRepository.findAllCategories();
    }

    @Override
    public List<AiTagModel> getAllAiModels() {
        return aiModelRepository.findByIsActiveTrue();
    }

    @Override
    public List<AiTagModel> getAiModelsByType(String modelType) {
        return aiModelRepository.findByModelType(modelType);
    }

    @Override
    @Transactional
    public AiTagModel createAiModel(AiTagModel model) {
        if (aiModelRepository.existsByModelCode(model.getModelCode())) {
            throw new RuntimeException("模型编码已存在");
        }
        return aiModelRepository.save(model);
    }

    @Override
    @Transactional
    public AiTagModel updateAiModel(Long id, AiTagModel model) {
        AiTagModel existing = aiModelRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("AI模型不存在"));
        
        existing.setModelName(model.getModelName());
        existing.setModelType(model.getModelType());
        existing.setTagId(model.getTagId());
        existing.setAlgorithm(model.getAlgorithm());
        existing.setModelConfig(model.getModelConfig());
        existing.setFeatureConfig(model.getFeatureConfig());
        existing.setTrainingConfig(model.getTrainingConfig());
        existing.setModelVersion(model.getModelVersion());
        existing.setAccuracy(model.getAccuracy());
        existing.setPrecision(model.getPrecision());
        existing.setRecall(model.getRecall());
        existing.setF1Score(model.getF1Score());
        
        return aiModelRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteAiModel(Long id) {
        AiTagModel model = aiModelRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("AI模型不存在"));
        
        model.setIsActive(false);
        aiModelRepository.save(model);
    }

    @Override
    public Optional<AiTagModel> getAiModelByCode(String modelCode) {
        return aiModelRepository.findByModelCode(modelCode);
    }

    @Override
    public List<AiTagTask> getAiTasksByModel(Long modelId) {
        return aiTaskRepository.findByModelIdOrderByCreatedAtDesc(modelId);
    }

    @Override
    public List<AiTagTask> getPendingAiTasks() {
        return aiTaskRepository.findPendingTasks("pending");
    }

    @Override
    @Transactional
    public AiTagTask createAiTask(AiTagTask task) {
        if (aiTaskRepository.existsByTaskCode(task.getTaskCode())) {
            throw new RuntimeException("任务编码已存在");
        }
        return aiTaskRepository.save(task);
    }

    @Override
    @Transactional
    public AiTagTask updateAiTaskStatus(Long id, String status) {
        AiTagTask task = aiTaskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("AI任务不存在"));
        
        task.setStatus(status);
        
        if ("running".equals(status)) {
            task.setStartTime(java.time.LocalDateTime.now());
        } else if ("completed".equals(status) || "failed".equals(status)) {
            task.setEndTime(java.time.LocalDateTime.now());
        }
        
        return aiTaskRepository.save(task);
    }

    @Override
    @Transactional
    public void cancelAiTask(Long id) {
        AiTagTask task = aiTaskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("AI任务不存在"));
        
        if (!"pending".equals(task.getStatus())) {
            throw new RuntimeException("只有待执行的任务可以取消");
        }
        
        task.setStatus("cancelled");
        aiTaskRepository.save(task);
    }
}

