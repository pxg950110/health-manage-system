package com.health.management.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.management.dto.*;
import com.health.management.entity.Patient;
import com.health.management.entity.Tag;
import com.health.management.feign.AIClient;
import com.health.management.repository.HealthExamRepository;
import com.health.management.repository.InpatientAdmissionRepository;
import com.health.management.repository.OutpatientVisitRepository;
import com.health.management.repository.PatientRepository;
import com.health.management.repository.TagRepository;
import com.health.management.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;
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
    private final AIClient aiClient;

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
    public Page<PatientDTO> searchPatients(String name, String patientNo, String phone, 
                                           String status, String riskLevel, Pageable pageable) {
        Page<Patient> patients = patientRepository.searchPatients(name, patientNo, phone, status, riskLevel, pageable);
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

        // 患者总数
        stats.put("total", patientRepository.count());

        // 住院人次 - 统计住院记录数
        long inpatientVisits = inpatientAdmissionRepository.count();
        stats.put("inpatientVisits", inpatientVisits);

        // 门诊人次 - 统计门诊就诊记录数
        long outpatientVisits = outpatientVisitRepository.count();
        stats.put("outpatientVisits", outpatientVisits);

        // 体检人次 - 统计体检记录数
        long healthExamVisits = healthExamRepository.count();
        stats.put("healthExamVisits", healthExamVisits);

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
    public com.health.management.dto.PatientImportDTO importFromExcel(org.springframework.web.multipart.MultipartFile file) {
        throw new UnsupportedOperationException("Excel导入功能暂未实现");
    }

    @Override
    @Transactional
    public com.health.management.dto.PatientImportDTO importFromParsedData(List<CreatePatientRequest> patients) {
        com.health.management.dto.PatientImportDTO result = new com.health.management.dto.PatientImportDTO();
        List<com.health.management.dto.PatientImportDTO.PatientImportError> errors = new ArrayList<>();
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
                errors.add(new com.health.management.dto.PatientImportDTO.PatientImportError(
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
        AISearchResult.QueryIntent.QueryIntentBuilder intentBuilder = AISearchResult.QueryIntent.builder()
                .type("search_by_condition")
                .entities(new ArrayList<>())
                .conditions(new ArrayList<>());

        String lowerQuery = query.toLowerCase();

        // 解析疾病关键词
        Pattern diseasePattern = Pattern.compile("(高血压|糖尿病|冠心病|脑卒中|慢性肾病|慢阻肺|哮喘|痛风|骨质疏松|帕金森|阿尔茨海默)");
        Matcher diseaseMatcher = diseasePattern.matcher(query);
        if (diseaseMatcher.find()) {
            String disease = diseaseMatcher.group(1);
            intentBuilder.entities(AISearchResult.QueryIntent.Entity.builder()
                    .type("disease")
                    .value(disease)
                    .confidence(0.9)
                    .build());
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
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
                intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                        .field("age")
                        .operator(">=")
                        .value(String.valueOf(age))
                        .displayText(age + "岁以上")
                        .build());
            } else if ("以下".equals(modifier)) {
                intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                        .field("age")
                        .operator("<=")
                        .value(String.valueOf(age))
                        .displayText(age + "岁以下")
                        .build());
            } else {
                intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                        .field("age")
                        .operator("~")
                        .value(String.valueOf(age))
                        .displayText(age + "岁左右")
                        .build());
            }
        }

        // 解析年龄段
        if (query.contains("老年") || query.contains("老人")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator(">=")
                    .value("60")
                    .displayText("老年患者(60岁以上)")
                    .build());
        } else if (query.contains("中年") || query.contains("中年人")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator("between")
                    .value("40,60")
                    .displayText("中年患者(40-60岁)")
                    .build());
        } else if (query.contains("青年") || query.contains("年轻人")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator("between")
                    .value("18,40")
                    .displayText("青年患者(18-40岁)")
                    .build());
        } else if (query.contains("儿童") || query.contains("少儿") || query.contains("小孩")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("age")
                    .operator("<=")
                    .value("18")
                    .displayText("儿童患者(18岁以下)")
                    .build());
        }

        // 解析性别
        if (lowerQuery.contains("男") && !lowerQuery.contains("女")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("gender")
                    .operator("=")
                    .value("male")
                    .displayText("男性")
                    .build());
        } else if (lowerQuery.contains("女")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("gender")
                    .operator("=")
                    .value("female")
                    .displayText("女性")
                    .build());
        }

        // 解析风险等级
        if (lowerQuery.contains("高危") || lowerQuery.contains("高风险") || lowerQuery.contains("critical")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel")
                    .operator("=")
                    .value("critical")
                    .displayText("高风险")
                    .build());
        } else if (lowerQuery.contains("中危") || lowerQuery.contains("中风险") || lowerQuery.contains("high")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel")
                    .operator("=")
                    .value("high")
                    .displayText("中高风险")
                    .build());
        } else if (lowerQuery.contains("低风险") || lowerQuery.contains("low")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("riskLevel")
                    .operator("=")
                    .value("low")
                    .displayText("低风险")
                    .build());
        }

        // 解析状态
        if (lowerQuery.contains("住院") || lowerQuery.contains("在院")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("status")
                    .operator("=")
                    .value("hospitalized")
                    .displayText("住院中")
                    .build());
        } else if (lowerQuery.contains("出院")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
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
            intentBuilder.entities(AISearchResult.QueryIntent.Entity.builder()
                    .type("city")
                    .value(city)
                    .confidence(0.85)
                    .build());
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("city")
                    .operator("contains")
                    .value(city)
                    .displayText(city + "市")
                    .build());
        }

        // 解析血型
        if (query.contains("A型") || query.contains("血型A")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("A")
                    .displayText("A型血")
                    .build());
        } else if (query.contains("B型") || query.contains("血型B")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("B")
                    .displayText("B型血")
                    .build());
        } else if (query.contains("AB型") || query.contains("血型AB")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("AB")
                    .displayText("AB型血")
                    .build());
        } else if (query.contains("O型") || query.contains("血型O")) {
            intentBuilder.conditions(AISearchResult.QueryIntent.Condition.builder()
                    .field("bloodType")
                    .operator("=")
                    .value("O")
                    .displayText("O型血")
                    .build());
        }

        return intentBuilder.build();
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
}
