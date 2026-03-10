package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.DynamicSearchRequest;
import com.health.usercenter.management.dto.PatientDTO;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.service.DynamicSearchService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 动态搜索服务实现 - 使用JPA Criteria API构建动态查询
 */
@Slf4j
@Service
public class DynamicSearchServiceImpl implements DynamicSearchService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<PatientDTO> dynamicSearch(DynamicSearchRequest request) {
        if (request.getConditions() == null || request.getConditions().isEmpty()) {
            // 无条件时返回全部
            return findAll(request.getPage(), request.getSize(), request.getSortBy(), request.getSortDir());
        }

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Patient> query = cb.createQuery(Patient.class);
        Root<Patient> root = query.from(Patient.class);

        // 构建WHERE条件
        List<Predicate> predicates = new ArrayList<>();
        for (DynamicSearchRequest.SearchCondition condition : request.getConditions()) {
            Predicate p = buildPredicate(cb, root, condition);
            if (p != null) {
                predicates.add(p);
            }
        }

        if (!predicates.isEmpty()) {
            query.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        // 排序
        applySort(cb, query, root, request.getSortBy(), request.getSortDir());

        // 分页
        int pageSize = request.getSize() > 0 ? request.getSize() : 10;
        int pageNumber = request.getPage() >= 0 ? request.getPage() : 0;

        TypedQuery<Patient> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(pageNumber * pageSize);
        typedQuery.setMaxResults(pageSize);

        List<Patient> results = typedQuery.getResultList();

        // 获取总数
        long total = countResults(cb, predicates);

        return new PageImpl<>(
                results.stream().map(this::convertToDTO).toList(),
                PageRequest.of(pageNumber, pageSize),
                total
        );
    }

    /**
     * 构建单个查询条件
     */
    private Predicate buildPredicate(CriteriaBuilder cb, Root<Patient> root, DynamicSearchRequest.SearchCondition condition) {
        String field = condition.getField();
        String operator = condition.getOperator();
        Object value = condition.getValue();

        if (value == null && !"isNull".equals(operator) && !"isNotNull".equals(operator)) {
            return null;
        }

        Path<?> path = getPath(root, field);

        return switch (operator) {
            case "=" -> cb.equal(path, value);
            case "!=" -> cb.notEqual(path, value);
            case ">", "gt" -> value instanceof Number n ?
                    cb.gt(path.as(Number.class), n) : cb.greaterThan(path.as(Comparable.class), (Comparable) value);
            case ">=", "gte" -> value instanceof Number n ?
                    cb.ge(path.as(Number.class), n) : cb.greaterThanOrEqualTo(path.as(Comparable.class), (Comparable) value);
            case "<", "lt" -> value instanceof Number n ?
                    cb.lt(path.as(Number.class), n) : cb.lessThan(path.as(Comparable.class), (Comparable) value);
            case "<=", "lte" -> value instanceof Number n ?
                    cb.le(path.as(Number.class), n) : cb.lessThanOrEqualTo(path.as(Comparable.class), (Comparable) value);
            case "like", "contains" -> cb.like(cb.lower(path.as(String.class)),
                    "%" + value.toString().toLowerCase() + "%");
            case "startsWith" -> cb.like(cb.lower(path.as(String.class)),
                    value.toString().toLowerCase() + "%");
            case "endsWith" -> cb.like(cb.lower(path.as(String.class)),
                    "%" + value.toString().toLowerCase());
            case "in" -> path.in(value);
            case "isNull" -> cb.isNull(path);
            case "isNotNull" -> cb.isNotNull(path);
            case "between" -> {
                if (value instanceof List<?> list && list.size() == 2) {
                    yield cb.between(path.as(Comparable.class),
                            (Comparable) list.get(0), (Comparable) list.get(1));
                } else if (value instanceof String str && str.contains("-")) {
                    // 处理 "30-40" 格式的年龄范围
                    String[] parts = str.split("-");
                    try {
                        int min = Integer.parseInt(parts[0].trim());
                        int max = Integer.parseInt(parts[1].trim());
                        yield cb.between(path.as(Integer.class), min, max);
                    } catch (NumberFormatException e) {
                        yield null;
                    }
                }
                yield null;
            }
            default -> null;
        };
    }

    /**
     * 获取字段路径，支持嵌套字段
     */
    private Path<?> getPath(Root<Patient> root, String field) {
        // 特殊字段处理
        if ("age".equals(field)) {
            // 年龄需要从birthDate计算
            return root.get("birthDate");
        }
        // JSON字段处理
        if ("medicalHistory".equals(field)) {
            return root.get("medicalHistory");
        }
        if ("allergies".equals(field)) {
            return root.get("allergies");
        }
        if ("familyHistory".equals(field)) {
            return root.get("familyHistory");
        }
        if ("tags".equals(field)) {
            return root.get("tags");
        }

        // 默认直接获取字段
        try {
            return root.get(field);
        } catch (IllegalArgumentException e) {
            // 字段不存在，返回null
            log.warn("Field not found: {}", field);
            return root.get("id"); // fallback
        }
    }

    /**
     * 应用排序
     */
    private void applySort(CriteriaBuilder cb, CriteriaQuery<Patient> query, Root<Patient> root,
                          String sortBy, String sortDir) {
        Path<?> path = getPath(root, sortBy);
        Order order = "asc".equalsIgnoreCase(sortDir) ?
                cb.asc(path) : cb.desc(path);
        query.orderBy(order);
    }

    /**
     * 计算结果总数
     */
    private long countResults(CriteriaBuilder cb, List<Predicate> predicates) {
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Patient> root = countQuery.from(Patient.class);

        if (!predicates.isEmpty()) {
            countQuery.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        countQuery.select(cb.count(root));
        return entityManager.createQuery(countQuery).getSingleResult();
    }

    /**
     * 无条件分页查询
     */
    private Page<PatientDTO> findAll(int page, int size, String sortBy, String sortDir) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Patient> query = cb.createQuery(Patient.class);
        Root<Patient> root = query.from(Patient.class);

        applySort(cb, query, root, sortBy, sortDir);

        TypedQuery<Patient> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(page * size);
        typedQuery.setMaxResults(size);

        List<Patient> results = typedQuery.getResultList();

        // 获取总数
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        countQuery.select(cb.count(countQuery.from(Patient.class)));
        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(
                results.stream().map(this::convertToDTO).toList(),
                PageRequest.of(page, size),
                total
        );
    }

    /**
     * 转换为DTO
     */
    private PatientDTO convertToDTO(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setPatientNo(patient.getPatientNo());
        dto.setName(patient.getName());
        dto.setIdCard(patient.getIdCard());
        dto.setGender(patient.getGender());
        dto.setPhone(patient.getPhone());
        dto.setEmergencyContact(patient.getEmergencyContact());
        dto.setEmergencyPhone(patient.getEmergencyPhone());
        dto.setProvince(patient.getProvince());
        dto.setCity(patient.getCity());
        dto.setDistrict(patient.getDistrict());
        dto.setAddress(patient.getAddress());
        dto.setBloodType(patient.getBloodType());
        dto.setStatus(patient.getStatus());
        dto.setRiskLevel(patient.getRiskLevel());
        dto.setDepartmentId(patient.getDepartmentId());

        // 计算年龄
        if (patient.getBirthDate() != null) {
            LocalDate birthDate = patient.getBirthDate();
            LocalDate now = LocalDate.now();
            int age = now.getYear() - birthDate.getYear();
            if (now.getDayOfYear() < birthDate.getDayOfYear()) {
                age--;
            }
            dto.setAge(age);
        }

        // TODO: 解析JSON字段
        // dto.setMedicalHistory(...);

        dto.setCreatedAt(patient.getCreatedAt());
        dto.setUpdatedAt(patient.getUpdatedAt());

        return dto;
    }

    @Override
    public FieldDefinitions getSupportedFields() {
        List<FieldDefinition> fields = List.of(
                // 基础字段
                new FieldDefinition("name", "患者姓名", "string", "p",
                        new String[]{"=", "like", "startsWith", "endsWith"}),
                new FieldDefinition("patientNo", "患者编号", "string", "p",
                        new String[]{"=", "like", "startsWith"}),
                new FieldDefinition("phone", "手机号", "string", "p",
                        new String[]{"=", "like", "startsWith"}),
                new FieldDefinition("idCard", "身份证号", "string", "p",
                        new String[]{"=", "like", "startsWith"}),
                new FieldDefinition("gender", "性别", "enum", "p",
                        new String[]{"=", "in"}),
                new FieldDefinition("age", "年龄", "integer", "p",
                        new String[]{"=", ">=", "<=", ">", "<", "between"}),
                new FieldDefinition("birthDate", "出生日期", "date", "p",
                        new String[]{"=", ">=", "<=", "between"}),
                new FieldDefinition("bloodType", "血型", "enum", "p",
                        new String[]{"=", "in"}),
                new FieldDefinition("province", "省份", "string", "p",
                        new String[]{"=", "like"}),
                new FieldDefinition("city", "城市", "string", "p",
                        new String[]{"=", "like"}),
                new FieldDefinition("district", "区县", "string", "p",
                        new String[]{"=", "like"}),
                new FieldDefinition("status", "患者状态", "enum", "p",
                        new String[]{"=", "in"}),
                new FieldDefinition("riskLevel", "风险等级", "enum", "p",
                        new String[]{"=", "in"}),
                new FieldDefinition("medicalHistory", "既往病史", "jsonb", "p",
                        new String[]{"contains", "like"}),
                new FieldDefinition("allergies", "过敏史", "jsonb", "p",
                        new String[]{"contains", "like"}),
                new FieldDefinition("familyHistory", "家族史", "jsonb", "p",
                        new String[]{"contains", "like"}),
                new FieldDefinition("tags", "标签", "jsonb", "p",
                        new String[]{"contains", "like"}),
                new FieldDefinition("departmentId", "科室ID", "long", "p",
                        new String[]{"=", "in"}),
                new FieldDefinition("createdAt", "创建时间", "datetime", "p",
                        new String[]{"=", ">=", "<=", "between"})
        );
        return new FieldDefinitions(fields);
    }
}

