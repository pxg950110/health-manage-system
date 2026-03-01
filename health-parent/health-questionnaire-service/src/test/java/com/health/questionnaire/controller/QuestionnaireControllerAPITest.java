package com.health.questionnaire.controller;

import com.health.questionnaire.config.TestConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.dto.PageResult;
import com.health.questionnaire.dto.*;
import com.health.questionnaire.service.QuestionnaireService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 问卷控制器API测试
 * 测试问卷模板管理、问题管理、用户问卷和统计相关接口
 */
@WebMvcTest(QuestionnaireController.class)
@ContextConfiguration(classes = TestConfig.class)
@TestPropertySource(properties = {
        "spring.cloud.nacos.config.import-check.enabled=false",
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false"
})
@DisplayName("问卷控制器API测试")
class QuestionnaireControllerAPITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuestionnaireService questionnaireService;

    // 测试数据
    private QuestionnaireTemplateDTO templateDTO;
    private QuestionDTO questionDTO;
    private UserQuestionnaireDTO userQuestionnaireDTO;
    private QuestionnaireStatisticsDTO statisticsDTO;
    private CreateTemplateRequest createTemplateRequest;
    private CreateQuestionRequest createQuestionRequest;
    private SubmitQuestionnaireRequest submitQuestionnaireRequest;

    @BeforeEach
    void setUp() {
        // 初始化问卷模板DTO
        templateDTO = new QuestionnaireTemplateDTO();
        templateDTO.setId(1L);
        templateDTO.setTitle("高血压风险评估问卷");
        templateDTO.setDescription("用于评估高血压风险的健康问卷");
        templateDTO.setDiseaseType("HYPERTENSION");
        templateDTO.setCategory("CARDIOVASCULAR");
        templateDTO.setVersion("1.0");
        templateDTO.setIsActive(1);
        templateDTO.setCreatedBy(100L);
        templateDTO.setCreatedAt(LocalDateTime.now());
        templateDTO.setSubmissionCount(150L);

        // 初始化问题DTO
        questionDTO = new QuestionDTO();
        questionDTO.setId(1L);
        questionDTO.setTemplateId(1L);
        questionDTO.setQuestionText("您是否有高血压家族史？");
        questionDTO.setQuestionType("single_choice");
        questionDTO.setOptions("[{\"value\":\"yes\",\"label\":\"是\"},{\"value\":\"no\",\"label\":\"否\"}]");
        questionDTO.setRequired(true);
        questionDTO.setOrderNum(1);

        // 初始化用户问卷DTO
        userQuestionnaireDTO = new UserQuestionnaireDTO();
        userQuestionnaireDTO.setId(1L);
        userQuestionnaireDTO.setUserId(100L);
        userQuestionnaireDTO.setTemplateId(1L);
        userQuestionnaireDTO.setTemplateTitle("高血压风险评估问卷");
        userQuestionnaireDTO.setAnswers("{\"1\":\"yes\"}");
        userQuestionnaireDTO.setStatus("completed");
        userQuestionnaireDTO.setCreatedAt(LocalDateTime.now());
        userQuestionnaireDTO.setCompletedAt(LocalDateTime.now());

        // 初始化统计数据DTO
        statisticsDTO = new QuestionnaireStatisticsDTO();
        statisticsDTO.setTemplateId(1L);
        statisticsDTO.setTemplateTitle("高血压风险评估问卷");
        statisticsDTO.setTotalSubmissions(150L);
        statisticsDTO.setCompletedSubmissions(120L);
        statisticsDTO.setPendingSubmissions(30L);
        statisticsDTO.setCompletionRate(80.0);
        statisticsDTO.setLastSubmissionTime(LocalDateTime.now());

        // 初始化创建模板请求
        createTemplateRequest = new CreateTemplateRequest();
        createTemplateRequest.setTitle("糖尿病风险评估问卷");
        createTemplateRequest.setDescription("用于评估糖尿病风险");
        createTemplateRequest.setDiseaseType("DIABETES");
        createTemplateRequest.setCategory("ENDOCRINE");
        createTemplateRequest.setVersion("1.0");

        // 初始化创建问题请求
        createQuestionRequest = new CreateQuestionRequest();
        createQuestionRequest.setTemplateId(1L);
        createQuestionRequest.setQuestionText("您是否经常感到口渴？");
        createQuestionRequest.setQuestionType("single_choice");
        createQuestionRequest.setOptions("[{\"value\":\"yes\",\"label\":\"是\"},{\"value\":\"no\",\"label\":\"否\"}]");
        createQuestionRequest.setRequired(true);
        createQuestionRequest.setOrderNum(2);

        // 初始化提交问卷请求
        submitQuestionnaireRequest = new SubmitQuestionnaireRequest();
        submitQuestionnaireRequest.setTemplateId(1L);
        submitQuestionnaireRequest.setAnswers("{\"1\":\"yes\",\"2\":\"no\"}");
        submitQuestionnaireRequest.setStatus("completed");
    }

    @Nested
    @DisplayName("问卷模板接口测试")
    class TemplateApiTests {

        @Test
        @DisplayName("获取激活的问卷模板列表 - 成功")
        void testGetActiveTemplates_Success() throws Exception {
            // Given
            List<QuestionnaireTemplateDTO> templates = List.of(templateDTO);
            when(questionnaireService.getActiveTemplates()).thenReturn(templates);

            // When & Then
            mockMvc.perform(get("/questionnaire/templates")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].id").value(1))
                    .andExpect(jsonPath("$.data[0].title").value("高血压风险评估问卷"))
                    .andExpect(jsonPath("$.data[0].diseaseType").value("HYPERTENSION"));

            verify(questionnaireService).getActiveTemplates();
        }

        @Test
        @DisplayName("获取激活的问卷模板列表 - 空列表")
        void testGetActiveTemplates_Empty() throws Exception {
            // Given
            when(questionnaireService.getActiveTemplates()).thenReturn(Collections.emptyList());

            // When & Then
            mockMvc.perform(get("/questionnaire/templates")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").isEmpty());

            verify(questionnaireService).getActiveTemplates();
        }

        @Test
        @DisplayName("按疾病类型获取问卷模板 - 成功")
        void testGetTemplatesByDiseaseType_Success() throws Exception {
            // Given
            List<QuestionnaireTemplateDTO> templates = List.of(templateDTO);
            when(questionnaireService.getTemplatesByDiseaseType("HYPERTENSION")).thenReturn(templates);

            // When & Then
            mockMvc.perform(get("/questionnaire/templates/disease/HYPERTENSION")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].diseaseType").value("HYPERTENSION"));

            verify(questionnaireService).getTemplatesByDiseaseType("HYPERTENSION");
        }

        @Test
        @DisplayName("获取问卷模板详情 - 成功")
        void testGetTemplateById_Success() throws Exception {
            // Given
            when(questionnaireService.getTemplateById(1L)).thenReturn(templateDTO);

            // When & Then
            mockMvc.perform(get("/questionnaire/templates/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("高血压风险评估问卷"));

            verify(questionnaireService).getTemplateById(1L);
        }

        @Test
        @DisplayName("创建问卷模板 - 成功")
        void testCreateTemplate_Success() throws Exception {
            // Given
            QuestionnaireTemplateDTO newTemplate = new QuestionnaireTemplateDTO();
            newTemplate.setId(2L);
            newTemplate.setTitle("糖尿病风险评估问卷");
            newTemplate.setDiseaseType("DIABETES");
            when(questionnaireService.createTemplate(any(CreateTemplateRequest.class))).thenReturn(newTemplate);

            // When & Then
            mockMvc.perform(post("/questionnaire/templates")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTemplateRequest)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(2))
                    .andExpect(jsonPath("$.data.title").value("糖尿病风险评估问卷"));

            verify(questionnaireService).createTemplate(any(CreateTemplateRequest.class));
        }

        @Test
        @DisplayName("更新问卷模板 - 成功")
        void testUpdateTemplate_Success() throws Exception {
            // Given
            QuestionnaireTemplateDTO updatedTemplate = new QuestionnaireTemplateDTO();
            updatedTemplate.setId(1L);
            updatedTemplate.setTitle("更新后的问卷标题");
            when(questionnaireService.updateTemplate(eq(1L), any(CreateTemplateRequest.class))).thenReturn(updatedTemplate);

            // When & Then
            mockMvc.perform(put("/questionnaire/templates/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTemplateRequest)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.title").value("更新后的问卷标题"));

            verify(questionnaireService).updateTemplate(eq(1L), any(CreateTemplateRequest.class));
        }

        @Test
        @DisplayName("删除问卷模板 - 成功")
        void testDeleteTemplate_Success() throws Exception {
            // Given
            doNothing().when(questionnaireService).deleteTemplate(1L);

            // When & Then
            mockMvc.perform(delete("/questionnaire/templates/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("问卷模板删除成功"));

            verify(questionnaireService).deleteTemplate(1L);
        }
    }

    @Nested
    @DisplayName("版本管理接口测试")
    class VersionApiTests {

        @Test
        @DisplayName("创建问卷新版本 - 成功")
        void testCreateNewVersion_Success() throws Exception {
            // Given
            QuestionnaireTemplateDTO newVersion = new QuestionnaireTemplateDTO();
            newVersion.setId(2L);
            newVersion.setTitle("高血压风险评估问卷");
            newVersion.setVersion("1.1");
            when(questionnaireService.createNewVersion(1L)).thenReturn(newVersion);

            // When & Then
            mockMvc.perform(post("/questionnaire/templates/1/versions")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(2))
                    .andExpect(jsonPath("$.data.version").value("1.1"));

            verify(questionnaireService).createNewVersion(1L);
        }

        @Test
        @DisplayName("获取问卷版本列表 - 成功")
        void testGetTemplateVersions_Success() throws Exception {
            // Given
            QuestionnaireTemplateDTO v1 = new QuestionnaireTemplateDTO();
            v1.setId(1L);
            v1.setVersion("1.0");

            QuestionnaireTemplateDTO v2 = new QuestionnaireTemplateDTO();
            v2.setId(2L);
            v2.setVersion("1.1");

            List<QuestionnaireTemplateDTO> versions = List.of(v2, v1);
            when(questionnaireService.getTemplateVersions(1L)).thenReturn(versions);

            // When & Then
            mockMvc.perform(get("/questionnaire/templates/1/versions")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.length()").value(2));

            verify(questionnaireService).getTemplateVersions(1L);
        }
    }

    @Nested
    @DisplayName("问题管理接口测试")
    class QuestionApiTests {

        @Test
        @DisplayName("获取模板问题列表 - 成功")
        void testGetTemplateQuestions_Success() throws Exception {
            // Given
            List<QuestionDTO> questions = List.of(questionDTO);
            when(questionnaireService.getTemplateQuestions(1L)).thenReturn(questions);

            // When & Then
            mockMvc.perform(get("/questionnaire/templates/1/questions")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].id").value(1))
                    .andExpect(jsonPath("$.data[0].questionText").value("您是否有高血压家族史？"));

            verify(questionnaireService).getTemplateQuestions(1L);
        }

        @Test
        @DisplayName("添加问题 - 成功")
        void testAddQuestion_Success() throws Exception {
            // Given
            QuestionDTO newQuestion = new QuestionDTO();
            newQuestion.setId(2L);
            newQuestion.setQuestionText("您是否经常感到口渴？");
            when(questionnaireService.addQuestion(any(CreateQuestionRequest.class))).thenReturn(newQuestion);

            // When & Then
            mockMvc.perform(post("/questionnaire/questions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createQuestionRequest)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(2))
                    .andExpect(jsonPath("$.data.questionText").value("您是否经常感到口渴？"));

            verify(questionnaireService).addQuestion(any(CreateQuestionRequest.class));
        }

        @Test
        @DisplayName("更新问题 - 成功")
        void testUpdateQuestion_Success() throws Exception {
            // Given
            QuestionDTO updatedQuestion = new QuestionDTO();
            updatedQuestion.setId(1L);
            updatedQuestion.setQuestionText("更新后的问题文本");
            when(questionnaireService.updateQuestion(eq(1L), any(CreateQuestionRequest.class))).thenReturn(updatedQuestion);

            // When & Then
            mockMvc.perform(put("/questionnaire/questions/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createQuestionRequest)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.questionText").value("更新后的问题文本"));

            verify(questionnaireService).updateQuestion(eq(1L), any(CreateQuestionRequest.class));
        }

        @Test
        @DisplayName("删除问题 - 成功")
        void testDeleteQuestion_Success() throws Exception {
            // Given
            doNothing().when(questionnaireService).deleteQuestion(1L);

            // When & Then
            mockMvc.perform(delete("/questionnaire/questions/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("问题删除成功"));

            verify(questionnaireService).deleteQuestion(1L);
        }

        @Test
        @DisplayName("重排问题顺序 - 成功")
        void testReorderQuestions_Success() throws Exception {
            // Given
            List<Long> questionIds = List.of(2L, 1L, 3L);
            doNothing().when(questionnaireService).reorderQuestions(anyLong(), anyList());

            // When & Then
            mockMvc.perform(put("/questionnaire/templates/1/questions/reorder")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(questionIds)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.message").value("问题顺序更新成功"));

            verify(questionnaireService).reorderQuestions(eq(1L), anyList());
        }
    }

    @Nested
    @DisplayName("用户问卷接口测试")
    class UserQuestionnaireApiTests {

        @Test
        @DisplayName("提交问卷答案 - 成功")
        void testSubmitQuestionnaire_Success() throws Exception {
            // Given
            when(questionnaireService.submitQuestionnaire(any(SubmitQuestionnaireRequest.class)))
                    .thenReturn(userQuestionnaireDTO);

            // When & Then
            mockMvc.perform(post("/questionnaire/submit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(submitQuestionnaireRequest)))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.status").value("completed"))
                    .andExpect(jsonPath("$.data.templateTitle").value("高血压风险评估问卷"));

            verify(questionnaireService).submitQuestionnaire(any(SubmitQuestionnaireRequest.class));
        }

        @Test
        @DisplayName("获取用户问卷列表 - 成功")
        void testGetUserQuestionnaires_Success() throws Exception {
            // Given
            PageResult<UserQuestionnaireDTO> pageResult = PageResult.of(
                    1, 10, 1L, List.of(userQuestionnaireDTO)
            );
            when(questionnaireService.getUserQuestionnaires(1, 10, null)).thenReturn(pageResult);

            // When & Then
            mockMvc.perform(get("/questionnaire/user")
                            .param("current", "1")
                            .param("size", "10")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.page").value(1))
                    .andExpect(jsonPath("$.data.size").value(10))
                    .andExpect(jsonPath("$.data.total").value(1))
                    .andExpect(jsonPath("$.data.records[0].id").value(1));

            verify(questionnaireService).getUserQuestionnaires(1, 10, null);
        }

        @Test
        @DisplayName("获取用户问卷列表 - 带状态筛选")
        void testGetUserQuestionnaires_WithStatus() throws Exception {
            // Given
            PageResult<UserQuestionnaireDTO> pageResult = PageResult.of(
                    1, 10, 1L, List.of(userQuestionnaireDTO)
            );
            when(questionnaireService.getUserQuestionnaires(1, 10, "completed")).thenReturn(pageResult);

            // When & Then
            mockMvc.perform(get("/questionnaire/user")
                            .param("current", "1")
                            .param("size", "10")
                            .param("status", "completed")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200));

            verify(questionnaireService).getUserQuestionnaires(1, 10, "completed");
        }

        @Test
        @DisplayName("获取用户问卷详情 - 成功")
        void testGetUserQuestionnaire_Success() throws Exception {
            // Given
            when(questionnaireService.getUserQuestionnaireById(1L)).thenReturn(userQuestionnaireDTO);

            // When & Then
            mockMvc.perform(get("/questionnaire/user/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.templateTitle").value("高血压风险评估问卷"));

            verify(questionnaireService).getUserQuestionnaireById(1L);
        }

        @Test
        @DisplayName("分析问卷答案 - 成功")
        void testAnalyzeQuestionnaire_Success() throws Exception {
            // Given
            UserQuestionnaireDTO analyzedDTO = new UserQuestionnaireDTO();
            analyzedDTO.setId(1L);
            analyzedDTO.setStatus("analyzed");
            analyzedDTO.setAiAnalysis("{\"risk\":\"high\",\"suggestions\":[\"减少盐摄入\"]}");
            when(questionnaireService.analyzeQuestionnaire(1L)).thenReturn(analyzedDTO);

            // When & Then
            mockMvc.perform(post("/questionnaire/analyze/1")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.status").value("analyzed"));

            verify(questionnaireService).analyzeQuestionnaire(1L);
        }
    }

    @Nested
    @DisplayName("统计接口测试")
    class StatisticsApiTests {

        @Test
        @DisplayName("获取问卷统计 - 成功")
        void testGetTemplateStatistics_Success() throws Exception {
            // Given
            when(questionnaireService.getTemplateStatistics(1L)).thenReturn(statisticsDTO);

            // When & Then
            mockMvc.perform(get("/questionnaire/templates/1/statistics")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data.templateId").value(1))
                    .andExpect(jsonPath("$.data.totalSubmissions").value(150))
                    .andExpect(jsonPath("$.data.completedSubmissions").value(120))
                    .andExpect(jsonPath("$.data.completionRate").value(80.0));

            verify(questionnaireService).getTemplateStatistics(1L);
        }

        @Test
        @DisplayName("获取所有问卷统计 - 成功")
        void testGetAllTemplateStatistics_Success() throws Exception {
            // Given
            List<QuestionnaireStatisticsDTO> statisticsList = List.of(statisticsDTO);
            when(questionnaireService.getAllTemplateStatistics()).thenReturn(statisticsList);

            // When & Then
            mockMvc.perform(get("/questionnaire/statistics")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data[0].templateId").value(1));

            verify(questionnaireService).getAllTemplateStatistics();
        }
    }

    @Nested
    @DisplayName("健康检查测试")
    class HealthCheckTests {

        @Test
        @DisplayName("健康检查 - 成功")
        void testHealth_Success() throws Exception {
            // When & Then
            mockMvc.perform(get("/questionnaire/health")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(200))
                    .andExpect(jsonPath("$.data").value("OK"));
        }
    }

    @Nested
    @DisplayName("参数验证测试")
    class ValidationTests {

        @Test
        @DisplayName("创建问卷模板 - 标题为空时验证失败")
        void testCreateTemplate_EmptyTitle() throws Exception {
            // Given
            CreateTemplateRequest invalidRequest = new CreateTemplateRequest();
            invalidRequest.setTitle("");
            invalidRequest.setDiseaseType("DIABETES");

            // When & Then
            mockMvc.perform(post("/questionnaire/templates")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("添加问题 - 模板ID为空时验证失败")
        void testAddQuestion_NullTemplateId() throws Exception {
            // Given
            CreateQuestionRequest invalidRequest = new CreateQuestionRequest();
            invalidRequest.setQuestionText("测试问题");
            invalidRequest.setQuestionType("single_choice");
            invalidRequest.setRequired(true);

            // When & Then
            mockMvc.perform(post("/questionnaire/questions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("提交问卷 - 模板ID为空时验证失败")
        void testSubmitQuestionnaire_NullTemplateId() throws Exception {
            // Given
            SubmitQuestionnaireRequest invalidRequest = new SubmitQuestionnaireRequest();
            invalidRequest.setAnswers("{}");
            invalidRequest.setStatus("completed");

            // When & Then
            mockMvc.perform(post("/questionnaire/submit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("提交问卷 - 答案为空时验证失败")
        void testSubmitQuestionnaire_EmptyAnswers() throws Exception {
            // Given
            SubmitQuestionnaireRequest invalidRequest = new SubmitQuestionnaireRequest();
            invalidRequest.setTemplateId(1L);
            invalidRequest.setAnswers("");

            // When & Then
            mockMvc.perform(post("/questionnaire/submit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }
    }
}
