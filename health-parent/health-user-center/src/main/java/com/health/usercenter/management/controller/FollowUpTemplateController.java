package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 随访模板管理 Controller
 * 临时使用内存存储，后续替换为数据库实现
 */
@Tag(name = "随访模板管理", description = "随访模板配置管理接口")
@RestController
@RequestMapping("/management/follow-up/templates")
@RequiredArgsConstructor
public class FollowUpTemplateController {

    private final TemplateStore templateStore = new TemplateStore();

    /**
     * 分页查询模板列表
     */
    @Operation(summary = "查询模板列表", description = "分页获取随访模板列表")
    @GetMapping
    public Result<Map<String, Object>> list(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {

        List<FollowUpTemplate> all = templateStore.findAll();
        int total = all.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);

        List<FollowUpTemplate> content = fromIndex < total
                ? all.subList(fromIndex, toIndex)
                : Collections.emptyList();

        Map<String, Object> result = new HashMap<>();
        result.put("content", content);
        result.put("totalElements", total);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        result.put("number", page - 1);
        result.put("size", size);
        result.put("first", page == 1);
        result.put("last", toIndex >= total);

        return Result.success(result);
    }

    /**
     * 获取模板详情
     */
    @Operation(summary = "获取模板详情", description = "根据ID获取随访模板详情")
    @GetMapping("/{id}")
    public Result<FollowUpTemplate> getById(
            @Parameter(description = "模板ID") @PathVariable Long id) {
        FollowUpTemplate template = templateStore.findById(id);
        if (template == null) {
            return Result.notFound("模板不存在: " + id);
        }
        return Result.success(template);
    }

    /**
     * 创建模板
     */
    @Operation(summary = "创建模板", description = "创建新的随访模板")
    @PostMapping
    public Result<FollowUpTemplate> create(@RequestBody FollowUpTemplate template) {
        FollowUpTemplate saved = templateStore.save(template);
        return Result.success(saved);
    }

    /**
     * 删除模板
     */
    @Operation(summary = "删除模板", description = "删除指定的随访模板")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @Parameter(description = "模板ID") @PathVariable Long id) {
        boolean removed = templateStore.deleteById(id);
        if (!removed) {
            return Result.notFound("模板不存在: " + id);
        }
        return Result.success();
    }

    // ==================== 内部类 ====================

    /**
     * 随访模板数据模型
     */
    @Data
    public static class FollowUpTemplate {
        private Long id;
        private String templateName;
        private String templateCode;
        private String description;
        private String followUpType;
        private Integer intervalDays;
        private Map<String, Object> contentConfig;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    /**
     * 内存存储（临时方案）
     */
    private static class TemplateStore {
        private final ConcurrentHashMap<Long, FollowUpTemplate> store = new ConcurrentHashMap<>();
        private final AtomicLong idGenerator = new AtomicLong(1);

        List<FollowUpTemplate> findAll() {
            return new ArrayList<>(store.values());
        }

        FollowUpTemplate findById(Long id) {
            return store.get(id);
        }

        FollowUpTemplate save(FollowUpTemplate template) {
            if (template.getId() == null) {
                template.setId(idGenerator.getAndIncrement());
                template.setCreatedAt(LocalDateTime.now());
            }
            template.setUpdatedAt(LocalDateTime.now());
            store.put(template.getId(), template);
            return template;
        }

        boolean deleteById(Long id) {
            return store.remove(id) != null;
        }
    }
}
