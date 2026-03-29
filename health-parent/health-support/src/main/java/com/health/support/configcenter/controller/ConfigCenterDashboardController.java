package com.health.support.configcenter.controller;

import com.health.support.audit.entity.ConfigChangeLog;
import com.health.support.audit.repository.ConfigChangeLogRepository;
import com.health.support.dictionary.repository.DictionaryRepository;
import com.health.support.guideline.repository.GuidelineDocumentRepository;
import com.health.support.metadata.common.Result;
import com.health.support.metadata.repository.DiseaseDefinitionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Configuration Center Dashboard Controller
 * <p>
 * Provides aggregated statistics and recent change activity for the
 * configuration center dashboard page. Counts are sourced from the
 * dictionary, guideline, disease-definition, and audit-log tables that
 * already exist inside the health-support service.
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/config-center/dashboard")
@RequiredArgsConstructor
@Tag(name = "Configuration Center Dashboard", description = "Dashboard statistics and recent activity for the configuration center")
public class ConfigCenterDashboardController {

    private final DictionaryRepository dictionaryRepository;
    private final GuidelineDocumentRepository guidelineDocumentRepository;
    private final DiseaseDefinitionRepository diseaseDefinitionRepository;
    private final ConfigChangeLogRepository configChangeLogRepository;

    // ================================================================
    //  GET  /config-center/dashboard/stats
    // ================================================================

    /**
     * Retrieve dashboard statistics.
     * <p>
     * Returns total counts for dictionaries, guideline documents,
     * chronic-disease configurations, and the number of guideline
     * documents that are currently pending review.
     * </p>
     *
     * @return key-value map with statistical counters
     */
    @Operation(
            summary = "Get dashboard statistics",
            description = "Returns aggregated counts of dictionaries, guidelines, chronic-disease configurations, and pending reviews"
    )
    @GetMapping("/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        log.debug("Fetching config-center dashboard statistics");

        long dictionaryCount = dictionaryRepository.count();
        long guidelineCount = guidelineDocumentRepository.count();
        long chronicDiseaseCount = diseaseDefinitionRepository.count();

        // "pending review" = guidelines whose status is REVIEW
        long pendingReviewCount = 0;
        try {
            // GuidelineStatus.REVIEW may not exist as enum value;
            // fall back safely if the enum is not available.
            pendingReviewCount = guidelineDocumentRepository.countByStatus(
                    com.health.support.guideline.enums.GuidelineStatus.REVIEWING
            );
        } catch (Exception e) {
            log.warn("Unable to count pending-review guidelines, defaulting to 0: {}", e.getMessage());
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("dictionaryCount", dictionaryCount);
        stats.put("guidelineCount", guidelineCount);
        stats.put("chronicDiseaseCount", chronicDiseaseCount);
        stats.put("pendingReviewCount", pendingReviewCount);

        // Optional fields expected by the frontend
        stats.put("dictionaryChange", 0);
        stats.put("guidelineChange", 0);
        stats.put("chronicDiseaseStatus", "published");
        stats.put("pendingDescription", pendingReviewCount > 0
                ? pendingReviewCount + " items pending review"
                : "No pending items");

        return Result.success(stats);
    }

    // ================================================================
    //  GET  /config-center/dashboard/recent-changes
    // ================================================================

    /**
     * Retrieve recent configuration changes.
     * <p>
     * Returns the most recent entries from the audit change-log table.
     * Each entry is transformed into the lightweight map structure that
     * the frontend expects ({@code id, type, typeLabel, name, action,
     * actionLabel, version, timestamp, timeAgo, user}).
     * </p>
     *
     * @param limit maximum number of records to return (default 10)
     * @return list of recent-change maps
     */
    @Operation(
            summary = "Get recent changes",
            description = "Returns the most recent configuration change records from the audit log"
    )
    @GetMapping("/recent-changes")
    public Result<List<Map<String, Object>>> getRecentChanges(
            @Parameter(description = "Maximum number of records to return")
            @RequestParam(defaultValue = "10") Integer limit) {
        log.debug("Fetching recent config changes, limit={}", limit);

        List<Map<String, Object>> result = new ArrayList<>();

        try {
            List<ConfigChangeLog> logs = configChangeLogRepository
                    .findAll(org.springframework.data.domain.Sort.by(
                            org.springframework.data.domain.Sort.Direction.DESC,
                            "createdAt"
                    ));

            // Apply limit
            int count = 0;
            for (ConfigChangeLog logEntry : logs) {
                if (count >= limit) {
                    break;
                }
                result.add(toChangeMap(logEntry));
                count++;
            }
        } catch (Exception e) {
            log.warn("Unable to fetch config change log, returning empty list: {}", e.getMessage());
            // Return empty list when audit table is not available yet
        }

        return Result.success(result);
    }

    // ================================================================
    //  Private helpers
    // ================================================================

    /**
     * Convert a {@link ConfigChangeLog} entity into the map structure
     * expected by the frontend {@code RecentChange} interface.
     */
    private Map<String, Object> toChangeMap(ConfigChangeLog entry) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", entry.getId());
        map.put("type", entry.getModule());
        map.put("typeLabel", resolveTypeLabel(entry.getModule()));
        map.put("name", resolveName(entry));
        map.put("action", lowercaseAction(entry.getAction()));
        map.put("actionLabel", resolveActionLabel(entry.getAction()));
        map.put("version", null); // no version tracking in audit log yet
        map.put("timestamp", entry.getCreatedAt() != null
                ? entry.getCreatedAt().toString()
                : null);
        map.put("timeAgo", formatTimeAgo(entry.getCreatedAt()));
        map.put("user", entry.getOperatorName());
        return map;
    }

    private String resolveTypeLabel(String module) {
        if (module == null) {
            return "Unknown";
        }
        return switch (module) {
            case "dictionary" -> "Data Dictionary";
            case "guideline" -> "Guideline";
            case "chronic-disease" -> "Chronic Disease Config";
            case "cdr-model" -> "CDR Model";
            case "ai-model" -> "AI Model";
            default -> module;
        };
    }

    private String resolveName(ConfigChangeLog entry) {
        if (entry.getChangeSummary() != null && !entry.getChangeSummary().isBlank()) {
            return entry.getChangeSummary();
        }
        if (entry.getEntityId() != null) {
            return entry.getModule() + " / " + entry.getEntityId();
        }
        return entry.getModule();
    }

    private String lowercaseAction(String action) {
        if (action == null) {
            return "update";
        }
        return action.toLowerCase();
    }

    private String resolveActionLabel(String action) {
        if (action == null) {
            return "Updated";
        }
        return switch (action.toUpperCase()) {
            case "CREATE" -> "Created";
            case "UPDATE" -> "Updated";
            case "DELETE" -> "Deleted";
            case "PUBLISH" -> "Published";
            case "IMPORT" -> "Imported";
            case "EXPORT" -> "Exported";
            default -> action;
        };
    }

    private String formatTimeAgo(java.time.LocalDateTime createdAt) {
        if (createdAt == null) {
            return "";
        }
        java.time.Duration duration = java.time.Duration.between(createdAt, java.time.LocalDateTime.now());
        long minutes = duration.toMinutes();
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + " min ago";
        }
        long hours = duration.toHours();
        if (hours < 24) {
            return hours + "h ago";
        }
        long days = duration.toDays();
        if (days < 30) {
            return days + "d ago";
        }
        return (days / 30) + "mo ago";
    }
}
