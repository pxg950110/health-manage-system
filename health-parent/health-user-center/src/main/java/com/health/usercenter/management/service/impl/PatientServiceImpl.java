package com.health.usercenter.management.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.usercenter.management.dto.*;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.entity.Tag;
import com.health.usercenter.management.repository.HealthExamRepository;
import com.health.usercenter.management.repository.InpatientAdmissionRepository;
import com.health.usercenter.management.repository.OutpatientVisitRepository;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.repository.TagRepository;
import com.health.usercenter.management.service.AIService;
import com.health.usercenter.management.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final TagRepository tagRepository;
    private final ObjectMapper objectMapper;
    private final InpatientAdmissionRepository inpatientAdmissionRepository;
    private final OutpatientVisitRepository outpatientVisitRepository;
    private final HealthExamRepository healthExamRepository;
    private final AIService aiService;

    // 存储对话会话（生产环境应使用Redis）
    private final Map<String, ChatSession> chatSessions = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public PatientDTO createPatient(CreatePatientRequest request) {
        Patient patient = new Patient();
        mapRequestToEntity(request, patient);
        
        if (patient.getPatientNo() == null || patient.getPatientNo().isEmpty()) {
            patient.setPatientNo(generatePatientNo());
        }
        
        if (patientRepository.existsByPatientNo(patient.getPatientNo())) {
            throw new RuntimeException("患者编号已存在: " + patient.getPatientNo());
        }
        
        patient = patientRepository.save(patient);
        return convertToDTO(patient);
    }

    @Override
    @Transactional
    public PatientDTO updatePatient(Long id, CreatePatientRequest request) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        
        mapRequestToEntity(request, patient);
        patient = patientRepository.save(patient);
        return convertToDTO(patient);
    }

    @Override
    public PatientDTO getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        return convertToDTO(patient);
    }

    @Override
    public PatientDTO getPatientByPatientNo(String patientNo) {
        Patient patient = patientRepository.findByPatientNo(patientNo)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientNo));
        return convertToDTO(patient);
    }

    @Override
    public Page<PatientDTO> searchPatients(String name, String patientNo, String phone, String gender,
                                           String status, String riskLevel, Pageable pageable) {
        Page<Patient> patients = patientRepository.searchPatients(name, patientNo, phone, gender,
                status, riskLevel, pageable);
        return patients.map(this::convertToDTO);
    }

    @Override
    public Page<PatientDTO> getPatientsByStatus(String status, Pageable pageable) {
        return patientRepository.findByStatus(status, pageable).map(this::convertToDTO);
    }

    @Override
    public Page<PatientDTO> getPatientsByRiskLevel(String riskLevel, Pageable pageable) {
        return patientRepository.findByRiskLevel(riskLevel, pageable).map(this::convertToDTO);
    }

    @Override
    public Page<PatientDTO> getPatientsByDepartment(Long departmentId, Pageable pageable) {
        return patientRepository.findByDepartmentId(departmentId, pageable).map(this::convertToDTO);
    }

    @Override
    @Transactional
    public void updatePatientStatus(Long id, String status) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        patient.setStatus(status);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void updatePatientRiskLevel(Long id, String riskLevel) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        patient.setRiskLevel(riskLevel);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void assignDoctor(Long patientId, Long doctorId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        patient.setPrimaryDoctorId(doctorId);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void assignNurse(Long patientId, Long nurseId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));
        patient.setPrimaryNurseId(nurseId);
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void addTags(Long patientId, List<Long> tagIds) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));

        List<Long> currentTags = parseJsonToLongList(patient.getTags());
        for (Long tagId : tagIds) {
            if (!currentTags.contains(tagId)) {
                currentTags.add(tagId);
            }
        }
        patient.setTags(convertListToJson(currentTags));
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void removeTags(Long patientId, List<Long> tagIds) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + patientId));

        List<Long> currentTags = parseJsonToLongList(patient.getTags());
        currentTags.removeAll(tagIds);
        patient.setTags(convertListToJson(currentTags));
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public void deletePatient(Long id) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("患者不存在: " + id));
        patient.setStatus("archived");
        patientRepository.save(patient);
    }

    @Override
    public Map<String, Long> getPatientStatistics() {
        Map<String, Long> stats = new HashMap<>();

        long totalCount = patientRepository.count();
        stats.put("total", totalCount);

        // 待随访 - 精神状态为 pending_follow_up 的患者
        long pendingFollowUp = patientRepository.countByStatus("pending_follow_up");
        stats.put("pendingFollowUp", pendingFollowUp);

        // 已纳入管理 - 精神状态为 in_management 的患者
        long inManagement = patientRepository.countByStatus("in_management");
        stats.put("inManagement", inManagement);

        // 未纳入管理 - 精神状态为 not_managed 的患者
        long notManaged = patientRepository.countByStatus("not_managed");
        stats.put("notManaged", notManaged);

        return stats;
    }

    @Override
    public String generatePatientNo() {
        String prefix = "P";
        String dateStr = LocalDateTime.now().toString().substring(0, 10).replace("-", "");
        long count = patientRepository.count() + 1;
        return String.format("%s%s%04d", prefix, dateStr, count);
    }

    private void mapRequestToEntity(CreatePatientRequest request, Patient patient) {
        patient.setName(request.getName());
        patient.setPatientNo(request.getPatientNo());
        patient.setIdCard(request.getIdCard());
        patient.setGender(request.getGender());
        patient.setBirthDate(request.getBirthDate());
        patient.setPhone(request.getPhone());
        patient.setEmergencyContact(request.getEmergencyContact());
        patient.setEmergencyPhone(request.getEmergencyPhone());
        patient.setProvince(request.getProvince());
        patient.setCity(request.getCity());
        patient.setDistrict(request.getDistrict());
        patient.setAddress(request.getAddress());
        patient.setBloodType(request.getBloodType());
        patient.setAllergies(convertListToJson(request.getAllergies()));
        patient.setMedicalHistory(convertListToJson(request.getMedicalHistory()));
        patient.setFamilyHistory(convertListToJson(request.getFamilyHistory()));
        patient.setPrimaryDoctorId(request.getPrimaryDoctorId());
        patient.setPrimaryNurseId(request.getPrimaryNurseId());
        patient.setDepartmentId(request.getDepartmentId());
        if (request.getRiskLevel() != null) {
            patient.setRiskLevel(request.getRiskLevel());
        }
        patient.setTags(convertListToJson(request.getTags() != null ? 
            request.getTags().stream().map(t -> (Object) t).collect(Collectors.toList()) : null));
    }

    private PatientDTO convertToDTO(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setPatientNo(patient.getPatientNo());
        dto.setName(patient.getName());
        dto.setIdCard(patient.getIdCard());
        dto.setGender(patient.getGender());
        dto.setBirthDate(patient.getBirthDate());
        
        if (patient.getBirthDate() != null) {
            dto.setAge(Period.between(patient.getBirthDate(), LocalDate.now()).getYears());
        }
        
        dto.setPhone(patient.getPhone());
        dto.setEmergencyContact(patient.getEmergencyContact());
        dto.setEmergencyPhone(patient.getEmergencyPhone());
        dto.setProvince(patient.getProvince());
        dto.setCity(patient.getCity());
        dto.setDistrict(patient.getDistrict());
        dto.setAddress(patient.getAddress());
        dto.setBloodType(patient.getBloodType());
        dto.setAllergies(parseJsonToList(patient.getAllergies()));
        dto.setMedicalHistory(parseJsonToList(patient.getMedicalHistory()));
        dto.setFamilyHistory(parseJsonToList(patient.getFamilyHistory()));
        dto.setPrimaryDoctorId(patient.getPrimaryDoctorId());
        dto.setPrimaryNurseId(patient.getPrimaryNurseId());
        dto.setDepartmentId(patient.getDepartmentId());
        dto.setStatus(patient.getStatus());
        dto.setRiskLevel(patient.getRiskLevel());
        dto.setCreatedAt(patient.getCreatedAt());
        dto.setUpdatedAt(patient.getUpdatedAt());
        
        List<Long> tagIds = parseJsonToLongList(patient.getTags());
        if (!tagIds.isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(tagIds);
            dto.setTags(tags.stream().map(this::convertTagToDTO).collect(Collectors.toList()));
        }
        
        return dto;
    }

    private TagDTO convertTagToDTO(Tag tag) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setCode(tag.getCode());
        dto.setName(tag.getName());
        dto.setColor(tag.getColor());
        dto.setIcon(tag.getIcon());
        dto.setDescription(tag.getDescription());
        return dto;
    }

    private String convertListToJson(List<?> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private List<String> parseJsonToList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    private List<Long> parseJsonToLongList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Long>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public com.health.usercenter.management.dto.PatientImportDTO importFromExcel(org.springframework.web.multipart.MultipartFile file) {
        throw new UnsupportedOperationException("Excel导入功能暂未实现");
    }

    @Override
    @Transactional
    public com.health.usercenter.management.dto.PatientImportDTO importFromParsedData(List<CreatePatientRequest> patients) {
        com.health.usercenter.management.dto.PatientImportDTO result = new com.health.usercenter.management.dto.PatientImportDTO();
        List<com.health.usercenter.management.dto.PatientImportDTO.PatientImportError> errors = new ArrayList<>();
        List<PatientDTO> importedPatients = new ArrayList<>();

        result.setTotal(patients.size());
        int successCount = 0;
        int failedCount = 0;

        for (int i = 0; i < patients.size(); i++) {
            CreatePatientRequest request = patients.get(i);
            try {
                PatientDTO patient = createPatient(request);
                importedPatients.add(patient);
                successCount++;
            } catch (Exception e) {
                failedCount++;
                errors.add(new com.health.usercenter.management.dto.PatientImportDTO.PatientImportError(
                    i + 1, request.getName(), e.getMessage()
                ));
            }
        }

        result.setSuccess(successCount);
        result.setFailed(failedCount);
        result.setErrors(errors);
        result.setImportedPatients(importedPatients);

        return result;
    }

    @Override
    public AISearchResult aiSearchPatients(AISearchRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("AI搜索患者: {}", request.getQuery());

        // 构建查询意图
        AISearchResult.QueryIntent intent = parseQueryIntent(request.getQuery());

        // 基于意图搜索患者
        List<PatientMatchDTO> matchedPatients = searchByIntent(intent, request.getSize());

        long duration = System.currentTimeMillis() - startTime;

        return AISearchResult.builder()
                .originalQuery(request.getQuery())
                .intent(intent)
                .patients(matchedPatients)
                .total(matchedPatients.size())
                .duration(duration)
                .hasMore(matchedPatients.size() >= request.getSize())
                .build();
    }

    /**
     * 解析查询意图
     */
    private AISearchResult.QueryIntent parseQueryIntent(String query) {
        List<AISearchResult.QueryIntent.Entity> entities = new ArrayList<>();
        List<AISearchResult.QueryIntent.Condition> conditions = new ArrayList<>();

        String lowerQuery = query.toLowerCase();

        // 解析疾病关键词
        Pattern diseasePattern = Pattern.compile("(高血压|糖尿病|冠心病|脑卒中|慢性肾病|慢阻肺|哮喘|痛风|骨质疏松|帕金森|阿尔茨海默)");
        Matcher diseaseMatcher = diseasePattern.matcher(query);
        if (diseaseMatcher.find()) {
            String disease = diseaseMatcher.group(1);
            entities.add(AISearchResult.QueryIntent.Entity.builder()
                    .type("disease")
                    .value(disease)
                    .confidence(0.9)
                    .build());
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("medicalHistory")
                    .operator("contains")
                    .value(disease)
                    .displayText("患有" + disease)
                    .build());
        }

        // 解析年龄范围
        Pattern agePattern = Pattern.compile("(\\d+)岁?(以上|以下|左右)?");
        Matcher ageMatcher = agePattern.matcher(query);
        if (ageMatcher.find()) {
            int age = Integer.parseInt(ageMatcher.group(1));
            String modifier = ageMatcher.group(2);

            if ("以上".equals(modifier)) {
                conditions.add(AISearchResult.QueryIntent.Condition.builder()
                        .field("age")
                        .operator(">=")
                        .value(String.valueOf(age))
                        .displayText(age + "岁以上")
                        .build());
            } else if ("以下".equals(modifier)) {
                conditions.add(AISearchResult.QueryIntent.Condition.builder()
                        .field("age")
                        .operator("<=")
                        .value(String.valueOf(age))
                        .displayText(age + "岁以下")
                        .build());
            } else {
                conditions.add(AISearchResult.QueryIntent.Condition.builder()
                        .field("age")
                        .operator("~")
                        .value(String.valueOf(age))
                        .displayText(age + "岁左右")
                        .build());
            }
        }

        // 解析年龄段
        if (query.contains("老年") || query.contains("老人")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator(">=")
                    .value("60")
                    .displayText("老年患者(60岁以上)")
                    .build());
        } else if (query.contains("中年") || query.contains("中年人")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator("between")
                    .value("40,60")
                    .displayText("中年患者(40-60岁)")
                    .build());
        } else if (query.contains("青年") || query.contains("年轻人")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator("between")
                    .value("18,40")
                    .displayText("青年患者(18-40岁)")
                    .build());
        } else if (query.contains("儿童") || query.contains("少儿") || query.contains("小孩")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator("<=")
                    .value("18")
                    .displayText("儿童患者(18岁以下)")
                    .build());
        }

        // 解析性别
        if (lowerQuery.contains("男") && !lowerQuery.contains("女")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("gender")
                    .operator("=")
                    .value("male")
                    .displayText("男性")
                    .build());
        } else if (lowerQuery.contains("女")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("gender")
                    .operator("=")
                    .value("female")
                    .displayText("女性")
                    .build());
        }

        // 解析风险等级
        if (lowerQuery.contains("高危") || lowerQuery.contains("高风险") || lowerQuery.contains("critical")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel")
                    .operator("=")
                    .value("critical")
                    .displayText("高风险")
                    .build());
        } else if (lowerQuery.contains("中危") || lowerQuery.contains("中风险") || lowerQuery.contains("high")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel")
                    .operator("=")
                    .value("high")
                    .displayText("中高风险")
                    .build());
        } else if (lowerQuery.contains("低风险") || lowerQuery.contains("low")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel")
                    .operator("=")
                    .value("low")
                    .displayText("低风险")
                    .build());
        }

        // 解析状态
        if (lowerQuery.contains("住院") || lowerQuery.contains("在院")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("status")
                    .operator("=")
                    .value("hospitalized")
                    .displayText("住院中")
                    .build());
        } else if (lowerQuery.contains("出院")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("status")
                    .operator("=")
                    .value("discharged")
                    .displayText("已出院")
                    .build());
        }

        // 解析地区
        Pattern cityPattern = Pattern.compile("(北京|上海|广州|深圳|杭州|南京|成都|重庆|武汉|西安|天津|青岛|大连|厦门|苏州|无锡)(市|人)?");
        Matcher cityMatcher = cityPattern.matcher(query);
        if (cityMatcher.find()) {
            String city = cityMatcher.group(1);
            entities.add(AISearchResult.QueryIntent.Entity.builder()
                    .type("city")
                    .value(city)
                    .confidence(0.85)
                    .build());
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("city")
                    .operator("contains")
                    .value(city)
                    .displayText(city + "市")
                    .build());
        }

        // 解析血型
        if (query.contains("A型") || query.contains("血型A")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("A")
                    .displayText("A型血")
                    .build());
        } else if (query.contains("B型") || query.contains("血型B")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("B")
                    .displayText("B型血")
                    .build());
        } else if (query.contains("AB型") || query.contains("血型AB")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("AB")
                    .displayText("AB型血")
                    .build());
        } else if (query.contains("O型") || query.contains("血型O")) {
            conditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("O")
                    .displayText("O型血")
                    .build());
        }

        return AISearchResult.QueryIntent.builder()
                .type("search_by_condition")
                .entities(entities)
                .conditions(conditions)
                .build();
    }

    /**
     * 基于意图搜索患者
     */
    private List<PatientMatchDTO> searchByIntent(AISearchResult.QueryIntent intent, int limit) {
        // 获取所有患者（生产环境应该使用数据库查询优化）
        List<Patient> allPatients = patientRepository.findAll();
        LocalDate now = LocalDate.now();

        List<PatientMatchDTO> results = new ArrayList<>();

        for (Patient patient : allPatients) {
            if (patient.getStatus() != null && patient.getStatus().equals("archived")) {
                continue; // 跳过已归档的患者
            }

            double score = 0.0;
            List<String> reasons = new ArrayList<>();
            List<PatientMatchDTO.HighlightField> highlights = new ArrayList<>();

            // 计算年龄
            int age = 0;
            if (patient.getBirthDate() != null) {
                age = Period.between(patient.getBirthDate(), now).getYears();
            }

            // 根据条件匹配计算分数
            for (AISearchResult.QueryIntent.Condition condition : intent.getConditions()) {
                double conditionScore = evaluateCondition(patient, condition, age);
                if (conditionScore > 0) {
                    score += conditionScore;
                    reasons.add(condition.getDisplayText());

                    // 添加高亮
                    if (conditionScore > 0.3) {
                        highlights.add(PatientMatchDTO.HighlightField.builder()
                                .field(condition.getField())
                                .label(getFieldLabel(condition.getField()))
                                .content(getFieldValue(patient, condition.getField()))
                                .matchedText(condition.getDisplayText())
                                .build());
                    }
                }
            }

            // 基础分：完全匹配至少一个条件
            if (score > 0) {
                score += 0.1; // 基础分
                results.add(PatientMatchDTO.builder()
                        .id(patient.getId())
                        .patientNo(patient.getPatientNo())
                        .name(patient.getName())
                        .gender(patient.getGender())
                        .age(age)
                        .phone(patient.getPhone())
                        .status(patient.getStatus())
                        .riskLevel(patient.getRiskLevel())
                        .score(Math.min(score, 1.0))
                        .reason(String.join("、", reasons))
                        .highlights(highlights)
                        .build());
            }
        }

        // 按分数排序并限制结果数量
        results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return results.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 评估条件匹配度
     */
    private double evaluateCondition(Patient patient, AISearchResult.QueryIntent.Condition condition, int age) {
        String field = condition.getField();
        String operator = condition.getOperator();
        String value = condition.getValue();

        switch (field) {
            case "age":
                return evaluateAgeCondition(age, operator, value);
            case "gender":
                return "male".equals(value) && "male".equals(patient.getGender()) ? 0.5 :
                       "female".equals(value) && "female".equals(patient.getGender()) ? 0.5 : 0;
            case "riskLevel":
                return value.equals(patient.getRiskLevel()) ? 0.4 : 0;
            case "status":
                return value.equals(patient.getStatus()) ? 0.3 : 0;
            case "city":
                return patient.getCity() != null && patient.getCity().contains(value) ? 0.3 : 0;
            case "bloodType":
                return value.equals(patient.getBloodType()) ? 0.2 : 0;
            case "medicalHistory":
                if (patient.getMedicalHistory() != null && !patient.getMedicalHistory().isEmpty()) {
                    try {
                        List<String> history = objectMapper.readValue(patient.getMedicalHistory(),
                                new TypeReference<List<String>>() {});
                        for (String item : history) {
                            if (item.contains(value)) {
                                return 0.8; // 疾病史匹配权重高
                            }
                        }
                    } catch (JsonProcessingException e) {
                        // 忽略解析错误
                    }
                }
                return 0;
            default:
                return 0;
        }
    }

    /**
     * 评估年龄条件
     */
    private double evaluateAgeCondition(int age, String operator, String value) {
        try {
            switch (operator) {
                case ">=":
                    return age >= Integer.parseInt(value) ? 0.3 : 0;
                case "<=":
                    return age <= Integer.parseInt(value) ? 0.3 : 0;
                case "between":
                    String[] parts = value.split(",");
                    if (parts.length == 2) {
                        int min = Integer.parseInt(parts[0]);
                        int max = Integer.parseInt(parts[1]);
                        return age >= min && age <= max ? 0.4 : 0;
                    }
                    return 0;
                case "~":
                    int target = Integer.parseInt(value);
                    int diff = Math.abs(age - target);
                    if (diff <= 2) return 0.4;
                    if (diff <= 5) return 0.2;
                    return 0;
                default:
                    return 0;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 获取字段标签
     */
    private String getFieldLabel(String field) {
        Map<String, String> labels = Map.of(
                "age", "年龄",
                "gender", "性别",
                "riskLevel", "风险等级",
                "status", "状态",
                "city", "城市",
                "bloodType", "血型",
                "medicalHistory", "病史"
        );
        return labels.getOrDefault(field, field);
    }

    /**
     * 获取字段值
     */
    private String getFieldValue(Patient patient, String field) {
        switch (field) {
            case "age":
                if (patient.getBirthDate() != null) {
                    return String.valueOf(Period.between(patient.getBirthDate(), LocalDate.now()).getYears()) + "岁";
                }
                return "-";
            case "gender":
                return "male".equals(patient.getGender()) ? "男" : "female".equals(patient.getGender()) ? "女" : "-";
            case "riskLevel":
                return patient.getRiskLevel() != null ? patient.getRiskLevel() : "-";
            case "status":
                return patient.getStatus() != null ? patient.getStatus() : "-";
            case "city":
                return patient.getCity() != null ? patient.getCity() : "-";
            case "bloodType":
                return patient.getBloodType() != null ? patient.getBloodType() : "-";
            case "medicalHistory":
                return patient.getMedicalHistory() != null ? patient.getMedicalHistory() : "-";
            default:
                return "-";
        }
    }

    // ==================== 对话式检索功能 ====================

    @Override
    public ChatSession createChatSession() {
        String sessionId = UUID.randomUUID().toString();
        long now = System.currentTimeMillis();

        ChatSession session = ChatSession.builder()
                .sessionId(sessionId)
                .status("active")
                .messages(new ArrayList<>())
                .conditions(null)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // 添加欢迎消息
        ChatMessage welcomeMsg = ChatMessage.builder()
                .role("assistant")
                .content("您好！我是您的智能检索助手。请告诉我您要查找什么样的患者，我会帮您提取搜索条件。\n\n" +
                        "【常用检索】\n" +
                        "1. 高血压患者\n" +
                        "2. 糖尿病患者\n" +
                        "3. 冠心病患者\n" +
                        "4. 老年患者（60岁以上）\n" +
                        "5. 住院患者\n" +
                        "6. 高风险患者\n" +
                        "7. 男性患者\n" +
                        "8. 女性患者\n" +
                        "9. A型血患者\n" +
                        "10. 本市患者\n\n" +
                        "您也可以直接输入自然语言描述，例如：\n" +
                        "• \"查找60岁以上患有高血压的患者\"\n" +
                        "• \"找出所有住院的糖尿病患者\"\n" +
                        "• \"女性老年高危患者\"")
                .timestamp(now)
                .build();

        session.getMessages().add(welcomeMsg);
        chatSessions.put(sessionId, session);

        log.info("创建对话会话: {}", sessionId);
        return session;
    }

    @Override
    public ChatSession processChatMessage(String sessionId, String userMessage) {
        ChatSession session = chatSessions.get(sessionId);
        if (session == null) {
            throw new RuntimeException("会话不存在: " + sessionId);
        }

        long now = System.currentTimeMillis();

        // 添加用户消息
        ChatMessage userMsg = ChatMessage.builder()
                .role("user")
                .content(userMessage)
                .timestamp(now)
                .build();
        session.getMessages().add(userMsg);

        // 使用AI服务解析用户输入，提取搜索条件（支持连续对话）
        ChatMessage.ExtractedConditions conditions = extractConditionsWithAI(userMessage, sessionId);

        // 构建助手回复
        String assistantReply = buildAssistantReply(conditions);

        ChatMessage assistantMsg = ChatMessage.builder()
                .role("assistant")
                .content(assistantReply)
                .timestamp(now)
                .conditions(conditions)
                .build();
        session.getMessages().add(assistantMsg);

        session.setConditions(conditions);
        session.setUpdatedAt(now);
        session.setStatus("waiting_confirm");

        chatSessions.put(sessionId, session);

        log.info("处理对话消息: sessionId={}, 提取条件: {}", sessionId, conditions);
        return session;
    }

    @Override
    public ChatSession confirmAndSearch(String sessionId) {
        ChatSession session = chatSessions.get(sessionId);
        if (session == null) {
            throw new RuntimeException("会话不存在: " + sessionId);
        }

        ChatMessage.ExtractedConditions conditions = session.getConditions();
        if (conditions == null) {
            throw new RuntimeException("没有可执行的搜索条件");
        }

        long now = System.currentTimeMillis();

        // 执行搜索
        Page<PatientDTO> searchResults = executeSearch(conditions, PageRequest.of(0, 20));

        // 构建结果消息
        String resultMsg;
        if (searchResults.getContent().isEmpty()) {
            resultMsg = "根据您的条件，没有找到匹配的患者。您可以尝试放宽搜索条件。";
        } else {
            resultMsg = String.format("为您找到 %d 位患者：\n\n", searchResults.getTotalElements());

            // 列出前5位患者
            for (int i = 0; i < Math.min(5, searchResults.getContent().size()); i++) {
                PatientDTO p = searchResults.getContent().get(i);
                resultMsg += String.format("%d. %s (%s) - %s岁 - %s\n",
                        i + 1, p.getName(), p.getPatientNo(),
                        p.getAge() != null ? p.getAge() : "-",
                        p.getPhone() != null ? p.getPhone() : "无电话");
            }

            if (searchResults.getTotalElements() > 5) {
                resultMsg += String.format("... 还有 %d 位患者\n", searchResults.getTotalElements() - 5);
            }
        }

        // 添加结果消息
        ChatMessage resultMessage = ChatMessage.builder()
                .role("assistant")
                .content(resultMsg)
                .timestamp(now)
                .build();
        session.getMessages().add(resultMessage);

        // 保存搜索结果
        Map<String, Object> results = new HashMap<>();
        results.put("patients", searchResults.getContent());
        results.put("total", searchResults.getTotalElements());
        session.setSearchResults(results);

        session.setStatus("executed");
        session.setUpdatedAt(now);

        chatSessions.put(sessionId, session);

        log.info("执行搜索: sessionId={}, 结果数: {}", sessionId, searchResults.getTotalElements());
        return session;
    }

    @Override
    public ChatSession resetChatSession(String sessionId) {
        ChatSession session = chatSessions.get(sessionId);
        if (session == null) {
            throw new RuntimeException("会话不存在: " + sessionId);
        }

        long now = System.currentTimeMillis();

        // 清空消息历史，只保留欢迎消息
        List<ChatMessage> messages = new ArrayList<>();

        // 重新添加欢迎消息
        ChatMessage welcomeMsg = ChatMessage.builder()
                .role("assistant")
                .content("您好！我是您的智能检索助手。请告诉我您要查找什么样的患者，我会帮您提取搜索条件。\n\n" +
                        "【常用检索】\n" +
                        "1. 高血压患者\n" +
                        "2. 糖尿病患者\n" +
                        "3. 冠心病患者\n" +
                        "4. 老年患者（60岁以上）\n" +
                        "5. 住院患者\n" +
                        "6. 高风险患者\n" +
                        "7. 男性患者\n" +
                        "8. 女性患者\n" +
                        "9. A型血患者\n" +
                        "10. 本市患者\n\n" +
                        "您也可以直接输入自然语言描述，例如：\n" +
                        "• \"查找60岁以上患有高血压的患者\"\n" +
                        "• \"找出所有住院的糖尿病患者\"\n" +
                        "• \"女性老年高危患者\"")
                .timestamp(now)
                .build();
        messages.add(welcomeMsg);

        session.setMessages(messages);
        session.setConditions(null);
        session.setSearchResults(null);
        session.setStatus("active");
        session.setUpdatedAt(now);

        chatSessions.put(sessionId, session);

        log.info("重置对话会话: {}", sessionId);
        return session;
    }

    /**
     * 使用AI服务从用户消息中提取搜索条件（支持条件累积）
     */
    private ChatMessage.ExtractedConditions extractConditionsWithAI(String message, String sessionId) {
        try {
            // 获取会话和已有条件
            ChatSession session = chatSessions.get(sessionId);
            ChatMessage.ExtractedConditions existingConditions = null;

            if (session != null && session.getConditions() != null) {
                existingConditions = session.getConditions();
            }

            // 调用AI服务解析（会累积条件）
            ChatMessage.ExtractedConditions newConditions = parseWithAIService(message, sessionId, existingConditions);

            // 返回新条件（包含累积的结果）
            return newConditions;

        } catch (Exception e) {
            log.warn("AI解析失败，降级使用本地解析: {}", e.getMessage());
            // 降级到本地解析，也需要累积条件
            ChatSession session = chatSessions.get(sessionId);
            ChatMessage.ExtractedConditions localConditions = extractConditions(message);
            return mergeConditions(session != null ? session.getConditions() : null, localConditions);
        }
    }

    /**
     * 使用AI服务解析查询（自动累积已有条件）
     */
    private ChatMessage.ExtractedConditions parseWithAIService(String message, String sessionId,
                                                              ChatMessage.ExtractedConditions existingConditions) {
        ChatSession session = chatSessions.get(sessionId);
        List<com.health.usercenter.management.dto.ChatMessage> conversationHistory = null;
        List<AISearchResult.QueryIntent.Condition> existingApiConditions = null;

        if (session != null) {
            // 转换对话历史格式
            if (session.getMessages() != null && !session.getMessages().isEmpty()) {
                conversationHistory = new ArrayList<>();
                for (ChatMessage msg : session.getMessages()) {
                    conversationHistory.add(com.health.usercenter.management.dto.ChatMessage.builder()
                            .role(msg.getRole())
                            .content(msg.getContent())
                            .timestamp(msg.getTimestamp())
                            .build());
                }
            }

            // 转换已有条件格式
            if (existingConditions != null) {
                existingApiConditions = convertToApiConditions(existingConditions);
            }
        }

        // 调用AI服务
        AIParseResponse aiResponse = aiService.parseSearchQuery(
                message,
                null, // userId
                sessionId,
                conversationHistory,
                existingApiConditions
        );

        if (aiResponse != null && aiResponse.getConditions() != null && !aiResponse.getConditions().isEmpty()) {
            ChatMessage.ExtractedConditions parsed = convertAIResponseToConditions(aiResponse);
            // 返回合并后的条件
            return parsed;
        }

        // AI没有返回新条件，返回已有条件
        return existingConditions != null ? existingConditions : ChatMessage.ExtractedConditions.builder().build();
    }

    /**
     * 合并新旧条件
     */
    private ChatMessage.ExtractedConditions mergeConditions(ChatMessage.ExtractedConditions existing,
                                                            ChatMessage.ExtractedConditions newConditions) {
        if (existing == null) {
            return newConditions;
        }
        if (newConditions == null) {
            return existing;
        }

        ChatMessage.ExtractedConditions.ExtractedConditionsBuilder builder = ChatMessage.ExtractedConditions.builder();

        // 合并所有字段（新条件覆盖旧的同名字段）
        builder.name(newConditions.getName() != null ? newConditions.getName() : existing.getName());
        builder.patientNo(newConditions.getPatientNo() != null ? newConditions.getPatientNo() : existing.getPatientNo());
        builder.phone(newConditions.getPhone() != null ? newConditions.getPhone() : existing.getPhone());
        builder.gender(newConditions.getGender() != null ? newConditions.getGender() : existing.getGender());

        // 年龄需要特殊处理
        if (newConditions.getAgeMin() != null || newConditions.getAgeMax() != null) {
            builder.ageMin(newConditions.getAgeMin() != null ? newConditions.getAgeMin() : existing.getAgeMin());
            builder.ageMax(newConditions.getAgeMax() != null ? newConditions.getAgeMax() : existing.getAgeMax());
        } else {
            builder.ageMin(existing.getAgeMin());
            builder.ageMax(existing.getAgeMax());
        }

        builder.status(newConditions.getStatus() != null ? newConditions.getStatus() : existing.getStatus());
        builder.riskLevel(newConditions.getRiskLevel() != null ? newConditions.getRiskLevel() : existing.getRiskLevel());
        builder.city(newConditions.getCity() != null ? newConditions.getCity() : existing.getCity());
        builder.bloodType(newConditions.getBloodType() != null ? newConditions.getBloodType() : existing.getBloodType());
        builder.diseaseKeyword(newConditions.getDiseaseKeyword() != null ? newConditions.getDiseaseKeyword() : existing.getDiseaseKeyword());

        // 合并描述列表
        List<String> descriptions = new ArrayList<>();
        if (existing.getDescriptions() != null) {
            descriptions.addAll(existing.getDescriptions());
        }
        if (newConditions.getDescriptions() != null) {
            // 只添加新条件中的描述（去重）
            for (String desc : newConditions.getDescriptions()) {
                if (!descriptions.contains(desc)) {
                    descriptions.add(desc);
                }
            }
        }
        builder.descriptions(descriptions);

        return builder.build();
    }

    /**
     * 将ExtractedConditions转换为API条件格式
     */
    private List<AISearchResult.QueryIntent.Condition> convertToApiConditions(ChatMessage.ExtractedConditions conditions) {
        List<AISearchResult.QueryIntent.Condition> apiConditions = new ArrayList<>();

        if (conditions.getName() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("name").operator("=").value(conditions.getName())
                    .displayText("患者姓名: " + conditions.getName()).build());
        }
        if (conditions.getGender() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("gender").operator("=").value(conditions.getGender())
                    .displayText("性别: " + ("male".equals(conditions.getGender()) ? "男" : "女")).build());
        }
        if (conditions.getAgeMin() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("age").operator(">=").value(String.valueOf(conditions.getAgeMin()))
                    .displayText(conditions.getAgeMin() + "岁以上").build());
        }
        if (conditions.getAgeMax() != null) {
            // 如果已经有最小值，需要更新range
            // 简化处理：这里假设ageMax单独出现时的情况
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("age").operator("<=").value(String.valueOf(conditions.getAgeMax()))
                    .displayText(conditions.getAgeMax() + "岁以下").build());
        }
        if (conditions.getDiseaseKeyword() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("medicalHistory").operator("contains").value(conditions.getDiseaseKeyword())
                    .displayText("患有" + conditions.getDiseaseKeyword()).build());
        }
        if (conditions.getStatus() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("status").operator("=").value(conditions.getStatus())
                    .displayText(getStatusDisplayName(conditions.getStatus())).build());
        }
        if (conditions.getRiskLevel() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel").operator("=").value(conditions.getRiskLevel())
                    .displayText(getRiskLevelDisplayName(conditions.getRiskLevel())).build());
        }
        if (conditions.getCity() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("city").operator("contains").value(conditions.getCity())
                    .displayText("城市: " + conditions.getCity()).build());
        }
        if (conditions.getBloodType() != null) {
            apiConditions.add(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType").operator("=").value(conditions.getBloodType())
                    .displayText("血型: " + conditions.getBloodType() + "型").build());
        }

        return apiConditions;
    }

    /**
     * 将AI响应转换为ExtractedConditions
     */
    private ChatMessage.ExtractedConditions convertAIResponseToConditions(AIParseResponse aiResponse) {
        ChatMessage.ExtractedConditions.ExtractedConditionsBuilder builder = ChatMessage.ExtractedConditions.builder();
        List<String> descriptions = new ArrayList<>();

        for (AIParseResponse.SearchCondition condition : aiResponse.getConditions()) {
            String field = condition.getField();
            String operator = condition.getOperator();
            String value = condition.getValue();

            switch (field) {
                case "name":
                    builder.name(value);
                    descriptions.add("患者姓名: " + value);
                    break;
                case "patientNo":
                    builder.patientNo(value);
                    descriptions.add("患者编号: " + value);
                    break;
                case "phone":
                    builder.phone(value);
                    descriptions.add("手机号: " + value);
                    break;
                case "gender":
                    builder.gender(value);
                    descriptions.add("性别: " + ("male".equals(value) ? "男" : "女"));
                    break;
                case "age":
                    if (">=".equals(operator)) {
                        builder.ageMin(Integer.parseInt(value));
                        descriptions.add("年龄: " + value + "岁以上");
                    } else if ("<=".equals(operator)) {
                        builder.ageMax(Integer.parseInt(value));
                        descriptions.add("年龄: " + value + "岁以下");
                    } else if (operator.contains(",")) {
                        String[] ages = value.split(",");
                        builder.ageMin(Integer.parseInt(ages[0]));
                        builder.ageMax(Integer.parseInt(ages[1]));
                        descriptions.add("年龄: " + value + "岁");
                    } else {
                        // 精确匹配，设置范围
                        int age = Integer.parseInt(value);
                        builder.ageMin(Math.max(0, age - 5));
                        builder.ageMax(age + 5);
                        descriptions.add("年龄: " + value + "岁左右");
                    }
                    break;
                case "status":
                    builder.status(value);
                    String statusText = getStatusDisplayName(value);
                    descriptions.add("状态: " + statusText);
                    break;
                case "riskLevel":
                    builder.riskLevel(value);
                    String riskText = getRiskLevelDisplayName(value);
                    descriptions.add("风险等级: " + riskText);
                    break;
                case "city":
                    builder.city(value);
                    descriptions.add("城市: " + value);
                    break;
                case "bloodType":
                    builder.bloodType(value);
                    descriptions.add("血型: " + value + "型");
                    break;
                case "medicalHistory":
                    builder.diseaseKeyword(value);
                    descriptions.add("疾病: " + value);
                    break;
            }
        }

        builder.descriptions(descriptions);
        return builder.build();
    }

    /**
     * 获取状态显示名称
     */
    private String getStatusDisplayName(String status) {
        switch (status) {
            case "active": return "在院";
            case "hospitalized": return "住院中";
            case "discharged": return "已出院";
            case "archived": return "已归档";
            default: return status;
        }
    }

    /**
     * 获取风险等级显示名称
     */
    private String getRiskLevelDisplayName(String riskLevel) {
        switch (riskLevel) {
            case "critical": return "高危";
            case "high": return "中高危";
            case "medium": return "中危";
            case "low": return "低危";
            default: return riskLevel;
        }
    }

    /**
     * 从用户消息中提取搜索条件（本地解析降级方案）
     */
    private ChatMessage.ExtractedConditions extractConditions(String message) {
        ChatMessage.ExtractedConditions.ExtractedConditionsBuilder builder = ChatMessage.ExtractedConditions.builder();
        List<String> descriptions = new ArrayList<>();

        String lowerMsg = message.toLowerCase();

        // 解析姓名（通常是中文姓名）
        Pattern namePattern = Pattern.compile("[\\u4e00-\\u9fa5]{2,4}(?=患者|的人|的病人|病人)");
        Matcher nameMatcher = namePattern.matcher(message);
        if (nameMatcher.find()) {
            builder.name(nameMatcher.group());
            descriptions.add("患者姓名: " + nameMatcher.group());
        }

        // 解析患者编号
        Pattern patientNoPattern = Pattern.compile("[Pp]\\d{8,12}|[0-9]{8,12}");
        Matcher patientNoMatcher = patientNoPattern.matcher(message);
        if (patientNoMatcher.find()) {
            builder.patientNo(patientNoMatcher.group());
            descriptions.add("患者编号: " + patientNoMatcher.group());
        }

        // 解析手机号
        Pattern phonePattern = Pattern.compile("1[3-9]\\d{9}");
        Matcher phoneMatcher = phonePattern.matcher(message);
        if (phoneMatcher.find()) {
            builder.phone(phoneMatcher.group());
            descriptions.add("手机号: " + phoneMatcher.group());
        }

        // 解析性别
        if (lowerMsg.contains("男") && !lowerMsg.contains("女")) {
            builder.gender("male");
            descriptions.add("性别: 男");
        } else if (lowerMsg.contains("女")) {
            builder.gender("female");
            descriptions.add("性别: 女");
        }

        // 解析年龄范围
        Pattern ageRangePattern = Pattern.compile("(\\d+)\\s*[至到-]\\s*(\\d+)\\s*[岁岁]");
        Matcher ageRangeMatcher = ageRangePattern.matcher(message);
        if (ageRangeMatcher.find()) {
            builder.ageMin(Integer.parseInt(ageRangeMatcher.group(1)));
            builder.ageMax(Integer.parseInt(ageRangeMatcher.group(2)));
            descriptions.add(String.format("年龄: %d-%d岁", ageRangeMatcher.group(1), ageRangeMatcher.group(2)));
        } else {
            // 单个年龄
            Pattern agePattern = Pattern.compile("(\\d+)\\s*[岁岁](以上|以下|左右)?");
            Matcher ageMatcher = agePattern.matcher(message);
            if (ageMatcher.find()) {
                int age = Integer.parseInt(ageMatcher.group(1));
                String modifier = ageMatcher.group(2);
                if ("以上".equals(modifier)) {
                    builder.ageMin(age);
                    descriptions.add("年龄: " + age + "岁以上");
                } else if ("以下".equals(modifier)) {
                    builder.ageMax(age);
                    descriptions.add("年龄: " + age + "岁以下");
                } else {
                    builder.ageMin(Math.max(0, age - 5));
                    builder.ageMax(age + 5);
                    descriptions.add("年龄: " + age + "岁左右");
                }
            }
        }

        // 解析年龄段
        if (message.contains("老年") || message.contains("老人")) {
            builder.ageMin(60);
            descriptions.add("年龄: 老年(60岁以上)");
        } else if (message.contains("中年") || message.contains("中年人")) {
            builder.ageMin(40);
            builder.ageMax(60);
            descriptions.add("年龄: 中年(40-60岁)");
        } else if (message.contains("青年") || message.contains("年轻人")) {
            builder.ageMin(18);
            builder.ageMax(40);
            descriptions.add("年龄: 青年(18-40岁)");
        } else if (message.contains("儿童") || message.contains("少儿") || message.contains("小孩")) {
            builder.ageMax(18);
            descriptions.add("年龄: 儿童(18岁以下)");
        }

        // 解析疾病关键词
        if (message.contains("高血压")) {
            builder.diseaseKeyword("高血压");
            descriptions.add("疾病: 高血压");
        } else if (message.contains("糖尿病")) {
            builder.diseaseKeyword("糖尿病");
            descriptions.add("疾病: 糖尿病");
        } else if (message.contains("冠心病") || message.contains("心脏病")) {
            builder.diseaseKeyword("冠心病");
            descriptions.add("疾病: 冠心病");
        } else if (message.contains("脑卒中") || message.contains("中风")) {
            builder.diseaseKeyword("脑卒中");
            descriptions.add("疾病: 脑卒中");
        } else if (message.contains("慢阻肺") || message.contains("COPD")) {
            builder.diseaseKeyword("慢阻肺");
            descriptions.add("疾病: 慢阻肺");
        } else if (message.contains("哮喘")) {
            builder.diseaseKeyword("哮喘");
            descriptions.add("疾病: 哮喘");
        }

        // 解析状态
        if (lowerMsg.contains("住院") || lowerMsg.contains("在院")) {
            builder.status("hospitalized");
            descriptions.add("状态: 住院中");
        } else if (lowerMsg.contains("出院")) {
            builder.status("discharged");
            descriptions.add("状态: 已出院");
        } else if (lowerMsg.contains("在院") || lowerMsg.contains("活跃")) {
            builder.status("active");
            descriptions.add("状态: 在院");
        }

        // 解析风险等级
        if (lowerMsg.contains("高危") || lowerMsg.contains("高风险")) {
            builder.riskLevel("critical");
            descriptions.add("风险等级: 高危");
        } else if (lowerMsg.contains("中危") || lowerMsg.contains("中风险") || lowerMsg.contains("高风险")) {
            builder.riskLevel("high");
            descriptions.add("风险等级: 中高危");
        } else if (lowerMsg.contains("低风险") || lowerMsg.contains("低危")) {
            builder.riskLevel("low");
            descriptions.add("风险等级: 低危");
        }

        // 解析血型
        if (message.contains("A型") || message.contains("血型A")) {
            builder.bloodType("A");
            descriptions.add("血型: A型");
        } else if (message.contains("B型") || message.contains("血型B")) {
            builder.bloodType("B");
            descriptions.add("血型: B型");
        } else if (message.contains("AB型") || message.contains("血型AB")) {
            builder.bloodType("AB");
            descriptions.add("血型: AB型");
        } else if (message.contains("O型") || message.contains("血型O")) {
            builder.bloodType("O");
            descriptions.add("血型: O型");
        }

        // 解析城市
        Pattern cityPattern = Pattern.compile("(北京|上海|广州|深圳|杭州|南京|成都|重庆|武汉|西安|天津|青岛|大连|厦门|苏州|无锡)(市|人)?");
        Matcher cityMatcher = cityPattern.matcher(message);
        if (cityMatcher.find()) {
            builder.city(cityMatcher.group(1));
            descriptions.add("城市: " + cityMatcher.group(1) + "市");
        }

        builder.descriptions(descriptions);
        return builder.build();
    }

    /**
     * 构建助手回复
     */
    private String buildAssistantReply(ChatMessage.ExtractedConditions conditions) {
        if (conditions.getDescriptions() == null || conditions.getDescriptions().isEmpty()) {
            return "抱歉，我没有从您的描述中识别出明确的搜索条件。\n\n" +
                    "请尝试使用以下方式描述：\n" +
                    "• \"查找60岁以上的高血压患者\"\n" +
                    "• \"找出所有住院的糖尿病患者\"\n" +
                    "• \"女性老年高危患者\"";
        }

        StringBuilder reply = new StringBuilder("我已理解您的需求，准备按以下条件搜索：\n\n");

        for (String desc : conditions.getDescriptions()) {
            reply.append("✓ ").append(desc).append("\n");
        }

        reply.append("\n请确认：\n");
        reply.append("• 回复 \"确认\" 或 \"搜索\" 开始检索\n");
        reply.append("• 回复 \"修改\" + 新条件来调整搜索\n");
        reply.append("• 回复 \"重置\" 清空所有条件");

        return reply.toString();
    }

    /**
     * 执行搜索
     */
    private Page<PatientDTO> executeSearch(ChatMessage.ExtractedConditions conditions, Pageable pageable) {
        // 根据提取的条件构建查询
        String name = conditions.getName();
        String patientNo = conditions.getPatientNo();
        String phone = conditions.getPhone();
        String gender = conditions.getGender();
        String status = conditions.getStatus();
        String riskLevel = conditions.getRiskLevel();
        Integer ageMin = conditions.getAgeMin();
        Integer ageMax = conditions.getAgeMax();

        // 基础搜索
        Page<PatientDTO> results = searchPatients(name, patientNo, phone, gender,
                status, riskLevel, pageable);

        // 年龄过滤（后处理）
        if (ageMin != null || ageMax != null) {
            List<PatientDTO> filtered = results.getContent().stream()
                    .filter(p -> {
                        if (p.getAge() == null) return false;
                        if (ageMin != null && p.getAge() < ageMin) return false;
                        if (ageMax != null && p.getAge() > ageMax) return false;
                        return true;
                    })
                    .toList();

            // 获取总数
            long total = filtered.size();

            // 分页处理
            int pageSize = pageable.getPageSize();
            int pageNumber = pageable.getPageNumber();
            int fromIndex = (int) Math.min(pageNumber * pageSize, filtered.size());
            int toIndex = (int) Math.min((pageNumber + 1) * pageSize, filtered.size());

            List<PatientDTO> pagedResults = fromIndex < filtered.size()
                    ? filtered.subList(fromIndex, toIndex)
                    : List.of();

            results = new org.springframework.data.domain.PageImpl<>(pagedResults, pageable, total);
        }

        // 如果有疾病关键词，需要过滤结果（这里简化处理，实际应该在数据库层查询）
        if (conditions.getDiseaseKeyword() != null) {
            List<PatientDTO> filtered = results.getContent().stream()
                    .filter(p -> p.getMedicalHistory() != null &&
                            p.getMedicalHistory().stream()
                                    .anyMatch(m -> m.contains(conditions.getDiseaseKeyword())))
                    .collect(Collectors.toList());
            results = new PageImpl<>(filtered, pageable, filtered.size());
        }

        // 年龄过滤
        if (conditions.getAgeMin() != null || conditions.getAgeMax() != null) {
            List<PatientDTO> filtered = results.getContent().stream()
                    .filter(p -> {
                        if (p.getAge() == null) return false;
                        if (conditions.getAgeMin() != null && p.getAge() < conditions.getAgeMin()) return false;
                        if (conditions.getAgeMax() != null && p.getAge() > conditions.getAgeMax()) return false;
                        return true;
                    })
                    .collect(Collectors.toList());
            results = new PageImpl<>(filtered, pageable, filtered.size());
        }

        // 性别过滤
        if (conditions.getGender() != null) {
            List<PatientDTO> filtered = results.getContent().stream()
                    .filter(p -> conditions.getGender().equals(p.getGender()))
                    .collect(Collectors.toList());
            results = new PageImpl<>(filtered, pageable, filtered.size());
        }

        // 城市过滤
        if (conditions.getCity() != null) {
            List<PatientDTO> filtered = results.getContent().stream()
                    .filter(p -> p.getCity() != null && p.getCity().contains(conditions.getCity()))
                    .collect(Collectors.toList());
            results = new PageImpl<>(filtered, pageable, filtered.size());
        }

        // 血型过滤
        if (conditions.getBloodType() != null) {
            List<PatientDTO> filtered = results.getContent().stream()
                    .filter(p -> conditions.getBloodType().equals(p.getBloodType()))
                    .collect(Collectors.toList());
            results = new PageImpl<>(filtered, pageable, filtered.size());
        }

        return results;
    }
}


