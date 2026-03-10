package com.health.datacenter.questionnaire.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.datacenter.questionnaire.dto.*;
import com.health.datacenter.questionnaire.entity.QuestionnaireQuestion;
import com.health.datacenter.questionnaire.entity.QuestionnaireTemplate;
import com.health.datacenter.questionnaire.entity.UserQuestionnaire;
import com.health.datacenter.questionnaire.feign.AIClient;
import com.health.datacenter.questionnaire.repository.QuestionnaireQuestionRepository;
import com.health.datacenter.questionnaire.repository.QuestionnaireTemplateRepository;
import com.health.datacenter.questionnaire.repository.UserQuestionnaireRepository;
import com.health.common.context.UserContext;
import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionnaireService {

    private final QuestionnaireTemplateRepository templateRepository;
    private final QuestionnaireQuestionRepository questionRepository;
    private final UserQuestionnaireRepository userQuestionnaireRepository;
    private final AIClient aiClient;
    private final ObjectMapper objectMapper;

    public List<QuestionnaireTemplateDTO> getActiveTemplates() {
        List<QuestionnaireTemplate> templates = templateRepository.findByIsActive(1, 
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return templates.stream()
                .map(this::convertTemplateToDTO)
                .collect(Collectors.toList());
    }

    public List<QuestionnaireTemplateDTO> getTemplatesByDiseaseType(String diseaseType) {
        List<QuestionnaireTemplate> templates = templateRepository.findByDiseaseTypeAndIsActive(diseaseType, 1);

        return templates.stream()
                .map(this::convertTemplateToDTO)
                .collect(Collectors.toList());
    }

    public QuestionnaireTemplateDTO getTemplateById(Long templateId) {
        QuestionnaireTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));
        return convertTemplateToDTO(template);
    }

    @Transactional
    public QuestionnaireTemplateDTO createTemplate(CreateTemplateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
            try {
                objectMapper.readTree(request.getQuestions());
            } catch (JsonProcessingException e) {
                throw new BusinessException("问题格式不正确，必须是有效的JSON格式");
            }
        }

        QuestionnaireTemplate template = new QuestionnaireTemplate();
        template.setTitle(request.getTitle());
        template.setDescription(request.getDescription());
        template.setDiseaseType(request.getDiseaseType());
        template.setCategory(request.getCategory());
        template.setVersion(request.getVersion() != null ? request.getVersion() : "1.0");
        template.setQuestions(request.getQuestions());
        template.setIsActive(1);
        template.setCreatedBy(userId);

        templateRepository.save(template);

        if (request.getQuestionList() != null && !request.getQuestionList().isEmpty()) {
            int order = 1;
            for (CreateQuestionRequest qRequest : request.getQuestionList()) {
                QuestionnaireQuestion question = new QuestionnaireQuestion();
                question.setTemplateId(template.getId());
                question.setQuestionText(qRequest.getQuestionText());
                question.setQuestionType(qRequest.getQuestionType());
                question.setOptions(qRequest.getOptions());
                question.setRequired(qRequest.getRequired());
                question.setOrderNum(qRequest.getOrderNum() != null ? qRequest.getOrderNum() : order++);
                questionRepository.save(question);
            }
        }

        log.info("问卷模板创建成功: userId={}, templateId={}", userId, template.getId());

        return convertTemplateToDTO(template);
    }

    @Transactional
    public QuestionnaireTemplateDTO updateTemplate(Long templateId, CreateTemplateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        QuestionnaireTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        template.setTitle(request.getTitle());
        template.setDescription(request.getDescription());
        template.setDiseaseType(request.getDiseaseType());
        template.setCategory(request.getCategory());
        template.setQuestions(request.getQuestions());

        templateRepository.save(template);

        log.info("问卷模板更新成功: userId={}, templateId={}", userId, templateId);

        return convertTemplateToDTO(template);
    }

    @Transactional
    public void deleteTemplate(Long templateId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        QuestionnaireTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        template.setIsActive(0);
        templateRepository.save(template);

        log.info("问卷模板删除成功: userId={}, templateId={}", userId, templateId);
    }

    @Transactional
    public QuestionnaireTemplateDTO createNewVersion(Long templateId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        QuestionnaireTemplate original = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        QuestionnaireTemplate newVersion = new QuestionnaireTemplate();
        newVersion.setTitle(original.getTitle());
        newVersion.setDescription(original.getDescription());
        newVersion.setDiseaseType(original.getDiseaseType());
        newVersion.setCategory(original.getCategory());
        newVersion.setQuestions(original.getQuestions());
        newVersion.setIsActive(1);
        newVersion.setCreatedBy(userId);

        String currentVersion = original.getVersion();
        if (currentVersion != null && currentVersion.contains(".")) {
            String[] parts = currentVersion.split("\\.");
            int minor = Integer.parseInt(parts[parts.length - 1]) + 1;
            StringBuilder newVersionStr = new StringBuilder();
            for (int i = 0; i < parts.length - 1; i++) {
                newVersionStr.append(parts[i]).append(".");
            }
            newVersionStr.append(minor);
            newVersion.setVersion(newVersionStr.toString());
        } else {
            newVersion.setVersion("1.1");
        }

        templateRepository.save(newVersion);

        List<QuestionnaireQuestion> originalQuestions = questionRepository.findByTemplateIdOrderByOrderNumAsc(templateId);
        for (QuestionnaireQuestion oq : originalQuestions) {
            QuestionnaireQuestion newQuestion = new QuestionnaireQuestion();
            newQuestion.setTemplateId(newVersion.getId());
            newQuestion.setQuestionText(oq.getQuestionText());
            newQuestion.setQuestionType(oq.getQuestionType());
            newQuestion.setOptions(oq.getOptions());
            newQuestion.setRequired(oq.getRequired());
            newQuestion.setOrderNum(oq.getOrderNum());
            questionRepository.save(newQuestion);
        }

        log.info("问卷模板新版本创建成功: userId={}, originalId={}, newId={}", userId, templateId, newVersion.getId());

        return convertTemplateToDTO(newVersion);
    }

    public List<QuestionnaireTemplateDTO> getTemplateVersions(Long templateId) {
        QuestionnaireTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        List<QuestionnaireTemplate> versions = templateRepository.findByTitleOrderByCreatedAtDesc(template.getTitle());
        return versions.stream()
                .map(this::convertTemplateToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserQuestionnaireDTO submitQuestionnaire(SubmitQuestionnaireRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        QuestionnaireTemplate template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        try {
            objectMapper.readTree(request.getAnswers());
        } catch (JsonProcessingException e) {
            throw new BusinessException("答案格式不正确，必须是有效的JSON格式");
        }

        UserQuestionnaire userQuestionnaire = new UserQuestionnaire();
        userQuestionnaire.setUserId(userId);
        userQuestionnaire.setTemplateId(request.getTemplateId());
        userQuestionnaire.setAnswers(request.getAnswers());
        userQuestionnaire.setStatus(request.getStatus());

        if ("completed".equals(request.getStatus())) {
            userQuestionnaire.setCompletedAt(LocalDateTime.now());
        }

        userQuestionnaireRepository.save(userQuestionnaire);

        log.info("用户问卷提交成功: userId={}, questionnaireId={}", userId, userQuestionnaire.getId());

        return convertUserQuestionnaireToDTO(userQuestionnaire, template.getTitle());
    }

    public PageResult<UserQuestionnaireDTO> getUserQuestionnaires(Integer current, Integer size, String status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        PageRequest pageRequest = PageRequest.of(current - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserQuestionnaire> resultPage;
        
        if (status != null && !status.isEmpty()) {
            resultPage = userQuestionnaireRepository.findByUserIdAndStatus(userId, status, pageRequest);
        } else {
            resultPage = userQuestionnaireRepository.findByUserId(userId, pageRequest);
        }

        return resultPage.getContent().stream()
                .map(uq -> {
                    String templateTitle = templateRepository.findById(uq.getTemplateId())
                            .map(QuestionnaireTemplate::getTitle)
                            .orElse("未知模板");
                    return convertUserQuestionnaireToDTO(uq, templateTitle);
                })
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> PageResult.of(resultPage.getNumber() + 1, resultPage.getSize(),
                                resultPage.getTotalElements(), list)
                ));
    }

    public UserQuestionnaireDTO getUserQuestionnaireById(Long questionnaireId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        UserQuestionnaire userQuestionnaire = userQuestionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new BusinessException("用户问卷不存在"));

        if (!userQuestionnaire.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该问卷");
        }

        String templateTitle = templateRepository.findById(userQuestionnaire.getTemplateId())
                .map(QuestionnaireTemplate::getTitle)
                .orElse("未知模板");

        return convertUserQuestionnaireToDTO(userQuestionnaire, templateTitle);
    }

    @Transactional
    public UserQuestionnaireDTO analyzeQuestionnaire(Long questionnaireId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        UserQuestionnaire userQuestionnaire = userQuestionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new BusinessException("用户问卷不存在"));

        if (!userQuestionnaire.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该问卷");
        }

        QuestionnaireTemplate template = templateRepository.findById(userQuestionnaire.getTemplateId())
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        Map<String, Object> aiRequest = Map.of(
                "userId", userId,
                "questionnaireId", questionnaireId,
                "templateTitle", template.getTitle(),
                "diseaseType", template.getDiseaseType() != null ? template.getDiseaseType() : "",
                "answers", userQuestionnaire.getAnswers(),
                "questions", template.getQuestions() != null ? template.getQuestions() : ""
        );

        Result<Map<String, Object>> response = aiClient.analyzeQuestionnaire(aiRequest);

        if (response.getCode() != 200 || response.getData() == null) {
            throw new BusinessException("AI服务调用失败: " + response.getMessage());
        }

        Map<String, Object> aiResult = response.getData();

        try {
            userQuestionnaire.setAiAnalysis(objectMapper.writeValueAsString(aiResult));
            userQuestionnaireRepository.save(userQuestionnaire);
        } catch (JsonProcessingException e) {
            log.error("AI分析结果序列化失败", e);
        }

        log.info("问卷分析完成: userId={}, questionnaireId={}", userId, questionnaireId);

        return convertUserQuestionnaireToDTO(userQuestionnaire, template.getTitle());
    }

    @Transactional
    public QuestionDTO addQuestion(CreateQuestionRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        QuestionnaireTemplate template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        if (request.getOrderNum() == null) {
            long count = questionRepository.countByTemplateId(request.getTemplateId());
            request.setOrderNum((int) count + 1);
        }

        QuestionnaireQuestion question = new QuestionnaireQuestion();
        question.setTemplateId(request.getTemplateId());
        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());
        question.setOptions(request.getOptions());
        question.setRequired(request.getRequired());
        question.setOrderNum(request.getOrderNum());

        questionRepository.save(question);

        log.info("问题添加成功: userId={}, templateId={}, questionId={}", userId, request.getTemplateId(), question.getId());

        return convertQuestionToDTO(question);
    }

    @Transactional
    public QuestionDTO updateQuestion(Long questionId, CreateQuestionRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        QuestionnaireQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new BusinessException("问题不存在"));

        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());
        question.setOptions(request.getOptions());
        question.setRequired(request.getRequired());
        if (request.getOrderNum() != null) {
            question.setOrderNum(request.getOrderNum());
        }

        questionRepository.save(question);

        log.info("问题更新成功: userId={}, questionId={}", userId, questionId);

        return convertQuestionToDTO(question);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        questionRepository.deleteById(questionId);

        log.info("问题删除成功: userId={}, questionId={}", userId, questionId);
    }

    public List<QuestionDTO> getTemplateQuestions(Long templateId) {
        List<QuestionnaireQuestion> questions = questionRepository.findByTemplateIdOrderByOrderNumAsc(templateId);
        return questions.stream()
                .map(this::convertQuestionToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void reorderQuestions(Long templateId, List<Long> questionIds) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        for (int i = 0; i < questionIds.size(); i++) {
            Long questionId = questionIds.get(i);
            QuestionnaireQuestion question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new BusinessException("问题不存在: " + questionId));
            if (!question.getTemplateId().equals(templateId)) {
                throw new BusinessException("问题不属于该模板: " + questionId);
            }
            question.setOrderNum(i + 1);
            questionRepository.save(question);
        }

        log.info("问题顺序更新成功: userId={}, templateId={}", userId, templateId);
    }

    public QuestionnaireStatisticsDTO getTemplateStatistics(Long templateId) {
        QuestionnaireTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new BusinessException("问卷模板不存在"));

        List<UserQuestionnaire> allSubmissions = userQuestionnaireRepository.findByTemplateId(templateId);

        QuestionnaireStatisticsDTO stats = new QuestionnaireStatisticsDTO();
        stats.setTemplateId(templateId);
        stats.setTemplateTitle(template.getTitle());
        stats.setTotalSubmissions((long) allSubmissions.size());

        long completedCount = allSubmissions.stream()
                .filter(q -> "completed".equals(q.getStatus()))
                .count();
        stats.setCompletedSubmissions(completedCount);

        long pendingCount = allSubmissions.stream()
                .filter(q -> "pending".equals(q.getStatus()) || "in_progress".equals(q.getStatus()))
                .count();
        stats.setPendingSubmissions(pendingCount);

        if (allSubmissions.size() > 0) {
            stats.setCompletionRate((double) completedCount / allSubmissions.size() * 100);
        } else {
            stats.setCompletionRate(0.0);
        }

        Optional<LocalDateTime> lastSubmission = allSubmissions.stream()
                .map(UserQuestionnaire::getCreatedAt)
                .max(LocalDateTime::compareTo);
        stats.setLastSubmissionTime(lastSubmission.orElse(null));

        List<QuestionnaireQuestion> questions = questionRepository.findByTemplateIdOrderByOrderNumAsc(templateId);
        List<QuestionnaireStatisticsDTO.QuestionStatisticsDTO> questionStats = new ArrayList<>();

        for (QuestionnaireQuestion question : questions) {
            QuestionnaireStatisticsDTO.QuestionStatisticsDTO qStats = new QuestionnaireStatisticsDTO.QuestionStatisticsDTO();
            qStats.setQuestionId(question.getId());
            qStats.setQuestionText(question.getQuestionText());
            qStats.setQuestionType(question.getQuestionType());

            Map<String, Long> optionDistribution = new HashMap<>();
            long totalResponses = 0;
            double sumScore = 0;
            Map<String, Long> answerCounts = new HashMap<>();

            for (UserQuestionnaire submission : allSubmissions) {
                if (submission.getAnswers() != null) {
                    try {
                        Map<String, Object> answers = objectMapper.readValue(submission.getAnswers(), 
                                new TypeReference<Map<String, Object>>() {});
                        String questionKey = String.valueOf(question.getId());
                        if (answers.containsKey(questionKey)) {
                            Object answer = answers.get(questionKey);
                            totalResponses++;
                            
                            if (answer instanceof String) {
                                answerCounts.merge((String) answer, 1L, Long::sum);
                            } else if (answer instanceof List) {
                                for (Object item : (List<?>) answer) {
                                    if (item != null) {
                                        answerCounts.merge(item.toString(), 1L, Long::sum);
                                    }
                                }
                            } else if (answer instanceof Number) {
                                sumScore += ((Number) answer).doubleValue();
                            }
                        }
                    } catch (JsonProcessingException e) {
                        log.warn("解析答案失败: submissionId={}", submission.getId());
                    }
                }
            }

            qStats.setTotalResponses(totalResponses);
            qStats.setOptionDistribution(answerCounts);

            if ("scale".equals(question.getQuestionType()) && totalResponses > 0) {
                qStats.setAverageScore(sumScore / totalResponses);
            }

            if (!answerCounts.isEmpty()) {
                qStats.setMostCommonAnswer(answerCounts.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse(null));
            }

            questionStats.add(qStats);
        }

        stats.setQuestionStatistics(questionStats);

        return stats;
    }

    public List<QuestionnaireStatisticsDTO> getAllTemplateStatistics() {
        List<QuestionnaireTemplate> activeTemplates = templateRepository.findByIsActive(1);
        return activeTemplates.stream()
                .map(t -> getTemplateStatistics(t.getId()))
                .collect(Collectors.toList());
    }

    // ==================== 分类和疾病类型接口 ====================

    public List<UserQuestionnaireDTO> getPatientFills(Long patientId) {
        List<UserQuestionnaire> userQuestionnaires = userQuestionnaireRepository.findByUserId(patientId);
        return userQuestionnaires.stream()
                .map(uq -> {
                    String templateTitle = templateRepository.findById(uq.getTemplateId())
                            .map(QuestionnaireTemplate::getTitle)
                            .orElse("未知模板");
                    return convertUserQuestionnaireToDTO(uq, templateTitle);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteFill(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        userQuestionnaireRepository.deleteById(id);
        log.info("问卷填写记录删除成功: userId={}, fillId={}", userId, id);
    }

    public List<CategoryDTO> getCategories() {
        List<CategoryDTO> categories = new ArrayList<>();

        categories.add(new CategoryDTO(1L, "健康评估", "health_assessment", "评估用户整体健康状况", 1));
        categories.add(new CategoryDTO(2L, "慢病管理", "chronic_disease", "针对慢性病患者的专项问卷", 2));
        categories.add(new CategoryDTO(3L, "生活质量", "quality_of_life", "评估患者生活质量", 3));
        categories.add(new CategoryDTO(4L, "心理健康", "mental_health", "心理健康评估问卷", 4));
        categories.add(new CategoryDTO(5L, "生活方式", "lifestyle", "生活方式和习惯评估", 5));
        categories.add(new CategoryDTO(6L, "营养评估", "nutrition", "营养状况评估", 6));
        categories.add(new CategoryDTO(7L, "运动评估", "exercise", "运动能力评估", 7));
        categories.add(new CategoryDTO(8L, "睡眠评估", "sleep", "睡眠质量评估", 8));

        return categories;
    }

    @Transactional
    public CategoryDTO createCategory(CreateCategoryRequest request) {
        CategoryDTO category = new CategoryDTO();
        category.setId(System.currentTimeMillis());
        category.setName(request.getName());
        category.setCode(request.getCode());
        category.setDescription(request.getDescription());
        category.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 99);

        log.info("问卷分类创建成功: name={}, code={}", category.getName(), category.getCode());

        return category;
    }

    public List<DiseaseTypeDTO> getDiseaseTypes() {
        List<DiseaseTypeDTO> diseaseTypes = new ArrayList<>();

        diseaseTypes.add(new DiseaseTypeDTO(1L, "高血压", "hypertension", "I10"));
        diseaseTypes.add(new DiseaseTypeDTO(2L, "糖尿病", "diabetes", "E11"));
        diseaseTypes.add(new DiseaseTypeDTO(3L, "冠心病", "coronary_heart_disease", "I25"));
        diseaseTypes.add(new DiseaseTypeDTO(4L, "脑卒中", "stroke", "I64"));
        diseaseTypes.add(new DiseaseTypeDTO(5L, "慢性阻塞性肺疾病", "copd", "J44"));
        diseaseTypes.add(new DiseaseTypeDTO(6L, "慢性肾病", "chronic_kidney_disease", "N18"));
        diseaseTypes.add(new DiseaseTypeDTO(7L, "骨质疏松", "osteoporosis", "M80"));
        diseaseTypes.add(new DiseaseTypeDTO(8L, "类风湿关节炎", "rheumatoid_arthritis", "M05"));
        diseaseTypes.add(new DiseaseTypeDTO(9L, "抑郁症", "depression", "F32"));
        diseaseTypes.add(new DiseaseTypeDTO(10L, "焦虑症", "anxiety", "F41"));

        return diseaseTypes;
    }

    private QuestionnaireTemplateDTO convertTemplateToDTO(QuestionnaireTemplate template) {
        QuestionnaireTemplateDTO dto = new QuestionnaireTemplateDTO();
        BeanUtils.copyProperties(template, dto);

        List<QuestionnaireQuestion> questions = questionRepository.findByTemplateIdOrderByOrderNumAsc(template.getId());
        if (!questions.isEmpty()) {
            dto.setQuestionList(questions.stream()
                    .map(this::convertQuestionToDTO)
                    .collect(Collectors.toList()));
        }

        long submissionCount = userQuestionnaireRepository.findByTemplateId(template.getId()).size();
        dto.setSubmissionCount(submissionCount);

        return dto;
    }

    private UserQuestionnaireDTO convertUserQuestionnaireToDTO(UserQuestionnaire userQuestionnaire, String templateTitle) {
        UserQuestionnaireDTO dto = new UserQuestionnaireDTO();
        BeanUtils.copyProperties(userQuestionnaire, dto);
        dto.setTemplateTitle(templateTitle);
        return dto;
    }

    private QuestionDTO convertQuestionToDTO(QuestionnaireQuestion question) {
        QuestionDTO dto = new QuestionDTO();
        BeanUtils.copyProperties(question, dto);
        return dto;
    }
}
