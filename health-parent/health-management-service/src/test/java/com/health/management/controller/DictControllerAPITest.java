package com.health.management.controller;

import com.health.management.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.entity.*;
import com.health.management.service.DictService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DictController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
    "spring.cloud.nacos.config.import-check.enabled=false",
    "spring.cloud.nacos.discovery.enabled=false",
    "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("字典管理Controller测试")
class DictControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DictService dictService;

    // ==================== 部门相关测试 ====================

    @Test
    @DisplayName("获取所有部门 - 成功")
    void testGetAllDepartments_Success() throws Exception {
        List<DictDepartment> departments = List.of(new DictDepartment());
        when(dictService.getAllDepartments()).thenReturn(departments);

        mockMvc.perform(get("/dict/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(dictService).getAllDepartments();
    }

    @Test
    @DisplayName("获取部门树 - 成功")
    void testGetDepartmentTree_Success() throws Exception {
        List<DictDepartment> departments = List.of(new DictDepartment());
        when(dictService.getDepartmentsByParent(any())).thenReturn(departments);

        mockMvc.perform(get("/dict/departments/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(dictService).getDepartmentsByParent(any());
    }

    @Test
    @DisplayName("创建部门 - 成功")
    void testCreateDepartment_Success() throws Exception {
        DictDepartment department = new DictDepartment();
        department.setName("心内科");

        when(dictService.createDepartment(any())).thenReturn(department);

        mockMvc.perform(post("/dict/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(department))))
                .andExpect(status().isOk());

        verify(dictService).createDepartment(any());
    }

    @Test
    @DisplayName("更新部门 - 成功")
    void testUpdateDepartment_Success() throws Exception {
        DictDepartment department = new DictDepartment();
        department.setName("心内科");

        when(dictService.updateDepartment(eq(1L), any())).thenReturn(department);

        mockMvc.perform(put("/dict/departments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(department))))
                .andExpect(status().isOk());

        verify(dictService).updateDepartment(eq(1L), any());
    }

    @Test
    @DisplayName("删除部门 - 成功")
    void testDeleteDepartment_Success() throws Exception {
        mockMvc.perform(delete("/dict/departments/1"))
                .andExpect(status().isOk());

        verify(dictService).deleteDepartment(1L);
    }

    // ==================== 员工相关测试 ====================

    @Test
    @DisplayName("获取所有员工 - 成功")
    void testGetAllStaff_Success() throws Exception {
        List<DictStaff> staffList = List.of(new DictStaff());
        when(dictService.getAllStaff()).thenReturn(staffList);

        mockMvc.perform(get("/dict/staff"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(dictService).getAllStaff();
    }

    @Test
    @DisplayName("根据部门获取员工 - 成功")
    void testGetStaffByDepartment_Success() throws Exception {
        List<DictStaff> staffList = List.of(new DictStaff());
        when(dictService.getStaffByDepartment(1L)).thenReturn(staffList);

        mockMvc.perform(get("/dict/staff/department/1"))
                .andExpect(status().isOk());

        verify(dictService).getStaffByDepartment(1L);
    }

    @Test
    @DisplayName("创建员工 - 成功")
    void testCreateStaff_Success() throws Exception {
        DictStaff staff = new DictStaff();
        staff.setName("张医生");

        when(dictService.createStaff(any())).thenReturn(staff);

        mockMvc.perform(post("/dict/staff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(staff))))
                .andExpect(status().isOk());

        verify(dictService).createStaff(any());
    }

    // ==================== 诊断相关测试 ====================

    @Test
    @DisplayName("搜索诊断 - 成功")
    void testSearchDiagnosis_Success() throws Exception {
        List<DictDiagnosisIcd10> diagnoses = List.of(new DictDiagnosisIcd10());
        when(dictService.searchDiagnosis("高血压")).thenReturn(diagnoses);

        mockMvc.perform(get("/dict/diagnosis/search")
                        .param("keyword", "高血压"))
                .andExpect(status().isOk());

        verify(dictService).searchDiagnosis("高血压");
    }

    @Test
    @DisplayName("获取慢病诊断 - 成功")
    void testGetChronicDiseases_Success() throws Exception {
        List<DictDiagnosisIcd10> diagnoses = List.of(new DictDiagnosisIcd10());
        when(dictService.getChronicDiseases()).thenReturn(diagnoses);

        mockMvc.perform(get("/dict/diagnosis/chronic"))
                .andExpect(status().isOk());

        verify(dictService).getChronicDiseases();
    }

    @Test
    @DisplayName("根据ICD编码获取诊断 - 成功")
    void testGetDiagnosisByCode_Success() throws Exception {
        DictDiagnosisIcd10 diagnosis = new DictDiagnosisIcd10();
        diagnosis.setIcdCode("I10");

        when(dictService.getDiagnosisByCode("I10")).thenReturn(Optional.of(diagnosis));

        mockMvc.perform(get("/dict/diagnosis/I10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.icdCode").value("I10"));

        verify(dictService).getDiagnosisByCode("I10");
    }

    @Test
    @DisplayName("根据ICD编码获取诊断 - 不存在")
    void testGetDiagnosisByCode_NotFound() throws Exception {
        when(dictService.getDiagnosisByCode("I99")).thenReturn(Optional.empty());

        mockMvc.perform(get("/dict/diagnosis/I99"))
                .andExpect(status().isNotFound());

        verify(dictService).getDiagnosisByCode("I99");
    }

    // ==================== 检查项目相关测试 ====================

    @Test
    @DisplayName("获取所有检查项目 - 成功")
    void testGetAllExamItems_Success() throws Exception {
        List<DictExamItem> items = List.of(new DictExamItem());
        when(dictService.getAllExamItems()).thenReturn(items);

        mockMvc.perform(get("/dict/exam"))
                .andExpect(status().isOk());

        verify(dictService).getAllExamItems();
    }

    @Test
    @DisplayName("根据分类获取检查项目 - 成功")
    void testGetExamItemsByCategory_Success() throws Exception {
        List<DictExamItem> items = List.of(new DictExamItem());
        when(dictService.getExamItemsByCategory("影像")).thenReturn(items);

        mockMvc.perform(get("/dict/exam/category/影像"))
                .andExpect(status().isOk());

        verify(dictService).getExamItemsByCategory("影像");
    }

    @Test
    @DisplayName("搜索检查项目 - 成功")
    void testSearchExamItems_Success() throws Exception {
        List<DictExamItem> items = List.of(new DictExamItem());
        when(dictService.searchExamItems("CT")).thenReturn(items);

        mockMvc.perform(get("/dict/exam/search")
                        .param("keyword", "CT"))
                .andExpect(status().isOk());

        verify(dictService).searchExamItems("CT");
    }

    // ==================== 检验项目相关测试 ====================

    @Test
    @DisplayName("获取所有检验项目 - 成功")
    void testGetAllLabItems_Success() throws Exception {
        List<DictLabItem> items = List.of(new DictLabItem());
        when(dictService.getAllLabItems()).thenReturn(items);

        mockMvc.perform(get("/dict/lab"))
                .andExpect(status().isOk());

        verify(dictService).getAllLabItems();
    }

    @Test
    @DisplayName("根据LOINC编码获取检验项目 - 成功")
    void testGetLabItemByLoincCode_Success() throws Exception {
        DictLabItem item = new DictLabItem();
        item.setLoincCode("1234-5");

        when(dictService.getLabItemByLoincCode("1234-5")).thenReturn(Optional.of(item));

        mockMvc.perform(get("/dict/lab/loinc/1234-5"))
                .andExpect(status().isOk());

        verify(dictService).getLabItemByLoincCode("1234-5");
    }

    // ==================== 药品相关测试 ====================

    @Test
    @DisplayName("获取所有药品 - 成功")
    void testGetAllDrugs_Success() throws Exception {
        List<DictDrug> drugs = List.of(new DictDrug());
        when(dictService.getAllDrugs()).thenReturn(drugs);

        mockMvc.perform(get("/dict/drug"))
                .andExpect(status().isOk());

        verify(dictService).getAllDrugs();
    }

    @Test
    @DisplayName("搜索药品 - 成功")
    void testSearchDrugs_Success() throws Exception {
        List<DictDrug> drugs = List.of(new DictDrug());
        when(dictService.searchDrugs("阿司匹林")).thenReturn(drugs);

        mockMvc.perform(get("/dict/drug/search")
                        .param("keyword", "阿司匹林"))
                .andExpect(status().isOk());

        verify(dictService).searchDrugs("阿司匹林");
    }

    @Test
    @DisplayName("获取OTC药品 - 成功")
    void testGetOtcDrugs_Success() throws Exception {
        List<DictDrug> drugs = List.of(new DictDrug());
        when(dictService.getOtcDrugs()).thenReturn(drugs);

        mockMvc.perform(get("/dict/drug/otc"))
                .andExpect(status().isOk());

        verify(dictService).getOtcDrugs();
    }

    // ==================== AI模型相关测试 ====================

    @Test
    @DisplayName("获取所有AI模型 - 成功")
    void testGetAllAiModels_Success() throws Exception {
        List<AiTagModel> models = List.of(new AiTagModel());
        when(dictService.getAllAiModels()).thenReturn(models);

        mockMvc.perform(get("/dict/ai-model"))
                .andExpect(status().isOk());

        verify(dictService).getAllAiModels();
    }

    @Test
    @DisplayName("根据类型获取AI模型 - 成功")
    void testGetAiModelsByType_Success() throws Exception {
        List<AiTagModel> models = List.of(new AiTagModel());
        when(dictService.getAiModelsByType("NER")).thenReturn(models);

        mockMvc.perform(get("/dict/ai-model/type/NER"))
                .andExpect(status().isOk());

        verify(dictService).getAiModelsByType("NER");
    }

    // ==================== AI任务相关测试 ====================

    @Test
    @DisplayName("获取待处理AI任务 - 成功")
    void testGetPendingAiTasks_Success() throws Exception {
        List<AiTagTask> tasks = List.of(new AiTagTask());
        when(dictService.getPendingAiTasks()).thenReturn(tasks);

        mockMvc.perform(get("/dict/ai-task/pending"))
                .andExpect(status().isOk());

        verify(dictService).getPendingAiTasks();
    }

    @Test
    @DisplayName("取消AI任务 - 成功")
    void testCancelAiTask_Success() throws Exception {
        mockMvc.perform(post("/dict/ai-task/1/cancel"))
                .andExpect(status().isOk());

        verify(dictService).cancelAiTask(1L);
    }
}
