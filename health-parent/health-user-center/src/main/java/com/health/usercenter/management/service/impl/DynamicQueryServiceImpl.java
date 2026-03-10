package com.health.usercenter.management.service.impl;

import com.health.usercenter.management.dto.AIParseResponse;
import com.health.usercenter.management.entity.Patient;
import com.health.usercenter.management.repository.PatientRepository;
import com.health.usercenter.management.service.DynamicQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 动态查询服务实现
 * 根据AI提取的搜索条件构建JPA动态查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicQueryServiceImpl implements DynamicQueryService {

    private final PatientRepository patientRepository;

    @Override
    public Page<Patient> searchByAIConditions(AIParseResponse aiParseResponse, Pageable pageable) {
        if (aiParseResponse == null || aiParseResponse.getConditions() == null || aiParseResponse.getConditions().isEmpty()) {
            log.warn("AI解析响应为空或无搜索条件，返回所有患者");
            return patientRepository.findAll(pageable);
        }

        Specification<Patient> spec = buildSpecification(aiParseResponse.getConditions());
        return patientRepository.findAll(spec, pageable);
    }

    @Override
    public List<Patient> searchByAIConditions(AIParseResponse aiParseResponse) {
        if (aiParseResponse == null || aiParseResponse.getConditions() == null || aiParseResponse.getConditions().isEmpty()) {
            log.warn("AI解析响应为空或无搜索条件，返回所有患者");
            return patientRepository.findAll();
        }

        Specification<Patient> spec = buildSpecification(aiParseResponse.getConditions());
        return patientRepository.findAll(spec);
    }

    @Override
    public Specification<Patient> buildSpecification(List<AIParseResponse.SearchCondition> conditions) {
        return (Specification<Patient>) (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            for (AIParseResponse.SearchCondition condition : conditions) {
                jakarta.persistence.criteria.Predicate predicate = buildPredicate(root, cb, condition);
                if (predicate != null) {
                    predicates.add(predicate);
                }
            }

            // 排除已归档的患者
            predicates.add(cb.notEqual(root.get("status"), "archived"));

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    /**
     * 根据条件构建单个Predicate
     */
    private jakarta.persistence.criteria.Predicate buildPredicate(
            jakarta.persistence.criteria.Root<Patient> root,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            AIParseResponse.SearchCondition condition) {
        String field = condition.getField();
        String operator = condition.getOperator();
        String value = condition.getValue();

        if (!StringUtils.hasText(field) || !StringUtils.hasText(value)) {
            log.debug("跳过无效条件: field={}, operator={}, value={}", field, operator, value);
            return null;
        }

        try {
            return switch (field) {
                // 姓名字段 - 模糊匹配
                case "name", "patientNo", "phone", "idCard" -> handleStringField(root, cb, field, operator, value);

                // 性别字段 - 精确匹配
                case "gender" -> handleGenderField(root, cb, value);

                // 年龄字段 - 范围查询
                case "age" -> handleAgeField(root, cb, operator, value);

                // 出生日期字段
                case "birthDate" -> handleDateField(root, cb, "birthDate", operator, value);

                // 状态字段
                case "status" -> {
                    String statusValue = normalizeStatus(value);
                    yield cb.equal(root.get("status"), statusValue);
                }

                // 风险等级字段
                case "riskLevel" -> {
                    String riskValue = normalizeRiskLevel(value);
                    yield cb.equal(root.get("riskLevel"), riskValue);
                }

                // 血型字段
                case "bloodType" -> cb.equal(root.get("bloodType"), value);

                // 城市字段 - 模糊匹配
                case "city", "province", "district" -> cb.like(
                        root.get(field),
                        "%" + value + "%"
                );

                // 医疗史字段 - JSON查询
                case "medicalHistory", "allergies", "familyHistory" -> handleJsonField(
                        root, cb, field, operator, value
                );

                // 医生/护士ID
                case "primaryDoctorId", "primaryNurseId", "departmentId" -> {
                    try {
                        Long longValue = Long.parseLong(value);
                        yield cb.equal(root.get(field), longValue);
                    } catch (NumberFormatException e) {
                        log.warn("无效的{}值: {}", field, value);
                        yield null;
                    }
                }

                // 创建时间字段
                case "createdAt", "updatedAt" -> handleDateField(root, cb, field, operator, value);

                // 默认情况 - 尝试字符串匹配
                default -> {
                    log.warn("未知字段: {}, 尝试字符串匹配", field);
                    yield cb.like(root.get(field), "%" + value + "%");
                }
            };
        } catch (Exception e) {
            log.error("构建条件时出错: field={}, operator={}, value={}, error={}",
                    field, operator, value, e.getMessage());
            return null;
        }
    }

    /**
     * 处理字符串字段
     */
    private jakarta.persistence.criteria.Predicate handleStringField(jakarta.persistence.criteria.Root<Patient> root,
                                         jakarta.persistence.criteria.CriteriaBuilder cb,
                                         String field, String operator, String value) {
        return switch (operator) {
            case "=" -> cb.equal(root.get(field), value);
            case "contains", "~" -> cb.like(root.get(field), "%" + value + "%");
            case "startsWith" -> cb.like(root.get(field), value + "%");
            case "endsWith" -> cb.like(root.get(field), "%" + value);
            case "!=", "<>" -> cb.notEqual(root.get(field), value);
            default -> cb.like(root.get(field), "%" + value + "%");
        };
    }

    /**
     * 处理性别字段（支持中文和英文）
     */
    private jakarta.persistence.criteria.Predicate handleGenderField(jakarta.persistence.criteria.Root<Patient> root,
                                         jakarta.persistence.criteria.CriteriaBuilder cb,
                                         String value) {
        String normalizedValue = switch (value.toLowerCase()) {
            case "男", "male", "m" -> "male";
            case "女", "female", "f" -> "female";
            default -> value;
        };
        return cb.equal(root.get("gender"), normalizedValue);
    }

    /**
     * 处理年龄字段（通过出生日期计算）
     */
    private jakarta.persistence.criteria.Predicate handleAgeField(jakarta.persistence.criteria.Root<Patient> root,
                                      jakarta.persistence.criteria.CriteriaBuilder cb,
                                      String operator, String value) {
        LocalDate today = LocalDate.now();

        // 解析年龄值
        int age;
        try {
            if (value.contains(",")) {
                // 年龄范围: "20,30" 表示 20-30岁
                String[] parts = value.split(",");
                if (parts.length == 2) {
                    int minAge = Integer.parseInt(parts[0].trim());
                    int maxAge = Integer.parseInt(parts[1].trim());

                    LocalDate minBirthDate = today.minusYears(maxAge + 1);
                    LocalDate maxBirthDate = today.minusYears(minAge);

                    return cb.between(root.get("birthDate"), minBirthDate, maxBirthDate);
                }
            }
            age = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("无法解析年龄值: {}", value);
            return null;
        }

        // 根据操作符计算出生日期范围
        LocalDate targetDate;
        return switch (operator) {
            case ">=" -> {
                targetDate = today.minusYears(age);
                yield cb.lessThanOrEqualTo(root.get("birthDate"), targetDate);
            }
            case "<=" -> {
                targetDate = today.minusYears(age + 1);
                yield cb.greaterThanOrEqualTo(root.get("birthDate"), targetDate);
            }
            case ">" -> {
                targetDate = today.minusYears(age + 1);
                yield cb.lessThan(root.get("birthDate"), targetDate);
            }
            case "<" -> {
                targetDate = today.minusYears(age);
                yield cb.greaterThan(root.get("birthDate"), targetDate);
            }
            case "=", "==" -> {
                LocalDate minBirthDate = today.minusYears(age + 1);
                LocalDate maxBirthDate = today.minusYears(age);
                yield cb.between(root.get("birthDate"), minBirthDate, maxBirthDate);
            }
            case "~" -> {
                // 年龄左右 ±3岁
                LocalDate minBirthDate = today.minusYears(age + 4);
                LocalDate maxBirthDate = today.minusYears(age - 3);
                yield cb.between(root.get("birthDate"), minBirthDate, maxBirthDate);
            }
            default -> {
                log.warn("未知的年龄操作符: {}, 使用精确匹配", operator);
                LocalDate minBirthDate = today.minusYears(age + 1);
                LocalDate maxBirthDate = today.minusYears(age);
                yield cb.between(root.get("birthDate"), minBirthDate, maxBirthDate);
            }
        };
    }

    /**
     * 处理日期字段
     */
    private jakarta.persistence.criteria.Predicate handleDateField(jakarta.persistence.criteria.Root<Patient> root,
                                       jakarta.persistence.criteria.CriteriaBuilder cb,
                                       String field, String operator, String value) {
        try {
            LocalDate dateValue = LocalDate.parse(value);
            return switch (operator) {
                case ">", ">=" -> cb.greaterThanOrEqualTo(root.get(field), dateValue);
                case "<", "<=" -> cb.lessThanOrEqualTo(root.get(field), dateValue);
                case "=" -> cb.equal(root.get(field), dateValue);
                default -> cb.equal(root.get(field), dateValue);
            };
        } catch (Exception e) {
            log.warn("无法解析日期值: {}", value);
            return null;
        }
    }

    /**
     * 处理JSON字段（医疗史、过敏史、家族史）
     */
    private jakarta.persistence.criteria.Predicate handleJsonField(jakarta.persistence.criteria.Root<Patient> root,
                                       jakarta.persistence.criteria.CriteriaBuilder cb,
                                       String field, String operator, String value) {
        // PostgreSQL JSON字段查询
        // 使用 like 操作符进行简单匹配
        if ("contains".equals(operator) || "~".equals(operator)) {
            return cb.like(root.get(field), "%" + value + "%");
        }
        return cb.like(root.get(field), "%" + value + "%");
    }

    /**
     * 标准化状态值
     */
    private String normalizeStatus(String value) {
        return switch (value.toLowerCase()) {
            case "在院", "住院", "active", "hospitalized" -> "hospitalized";
            case "出院", "discharged" -> "discharged";
            case "归档", "archived" -> "archived";
            default -> "active";
        };
    }

    /**
     * 标准化风险等级值
     */
    private String normalizeRiskLevel(String value) {
        return switch (value.toLowerCase()) {
            case "高危", "临界", "critical" -> "critical";
            case "中高危", "高风险", "high" -> "high";
            case "中危", "中风险", "medium" -> "medium";
            case "低危", "低风险", "low" -> "low";
            default -> value.toLowerCase();
        };
    }
}

