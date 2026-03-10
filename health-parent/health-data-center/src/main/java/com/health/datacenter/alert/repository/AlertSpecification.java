package com.health.datacenter.alert.repository;

import com.health.datacenter.alert.entity.Alert;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 预警查询条件构造器
 */
public class AlertSpecification {

    public static Specification<Alert> buildSpecification(
            Long patientId,
            List<Alert.AlertType> alertTypes,
            List<Alert.AlertSeverity> severities,
            List<Alert.AlertStatus> statuses,
            Long ruleId,
            Long handledBy,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String keyword
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (patientId != null) {
                predicates.add(cb.equal(root.get("patientId"), patientId));
            }

            if (alertTypes != null && !alertTypes.isEmpty()) {
                predicates.add(root.get("alertType").in(alertTypes));
            }

            if (severities != null && !severities.isEmpty()) {
                predicates.add(root.get("severity").in(severities));
            }

            if (statuses != null && !statuses.isEmpty()) {
                predicates.add(root.get("status").in(statuses));
            }

            if (ruleId != null) {
                predicates.add(cb.equal(root.get("ruleId"), ruleId));
            }

            if (handledBy != null) {
                predicates.add(cb.equal(root.get("handledBy"), handledBy));
            }

            if (startTime != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startTime));
            }

            if (endTime != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endTime));
            }

            if (keyword != null && !keyword.isEmpty()) {
                String likeKeyword = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("title"), likeKeyword),
                        cb.like(root.get("description"), likeKeyword)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
