package com.health.usercenter.management.controller;

import com.health.common.dto.Result;
import com.health.usercenter.management.entity.Tag;
import com.health.usercenter.management.entity.Terminology;
import com.health.usercenter.management.entity.TerminologyCategory;
import com.health.usercenter.management.repository.TagRepository;
import com.health.usercenter.management.repository.TerminologyRepository;
import com.health.usercenter.management.repository.TerminologyCategoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@io.swagger.v3.oas.annotations.tags.Tag(name = "术语与标签管理", description = "医学术语和标签管理接口")
@RestController
@RequestMapping("/management")
@RequiredArgsConstructor
public class TerminologyController {

    private final TerminologyRepository terminologyRepository;
    private final TerminologyCategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    // ==================== 术语分类管理 ====================

    @Operation(summary = "获取术语分类树", description = "获取术语分类的树形结构")
    @GetMapping("/terminology-categories/tree")
    public Result<List<Map<String, Object>>> getCategoryTree() {
        List<TerminologyCategory> rootCategories = categoryRepository.findByParentIdIsNullOrderBySortOrderAsc();
        List<Map<String, Object>> tree = new ArrayList<>();
        for (TerminologyCategory category : rootCategories) {
            tree.add(buildCategoryTree(category));
        }
        return Result.success(tree);
    }

    private Map<String, Object> buildCategoryTree(TerminologyCategory category) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", category.getId());
        node.put("name", category.getName());
        node.put("englishName", category.getEnglishName());
        node.put("code", category.getCode());
        node.put("description", category.getDescription());
        node.put("parentId", category.getParentId());
        node.put("sortOrder", category.getSortOrder());
        node.put("isActive", category.getIsActive());
        node.put("terminologyCount", categoryRepository.countActiveTerminologiesByCategoryId(category.getId()));

        List<TerminologyCategory> children = categoryRepository.findByParentIdOrderBySortOrderAsc(category.getId());
        if (!children.isEmpty()) {
            List<Map<String, Object>> childNodes = new ArrayList<>();
            for (TerminologyCategory child : children) {
                childNodes.add(buildCategoryTree(child));
            }
            node.put("children", childNodes);
        }
        return node;
    }

    @Operation(summary = "获取所有术语分类", description = "获取所有术语分类列表")
    @GetMapping("/terminology-categories")
    public Result<List<TerminologyCategory>> getAllCategories() {
        List<TerminologyCategory> categories = categoryRepository.findByIsActiveTrueOrderBySortOrderAsc();
        return Result.success(categories);
    }

    @Operation(summary = "创建术语分类", description = "创建新的术语分类")
    @PostMapping("/terminology-categories")
    public Result<TerminologyCategory> createCategory(@RequestBody TerminologyCategory category) {
        if (category.getCode() != null && categoryRepository.existsByCode(category.getCode())) {
            throw new RuntimeException("分类编码已存在: " + category.getCode());
        }
        category = categoryRepository.save(category);
        return Result.success(category);
    }

    @Operation(summary = "更新术语分类", description = "更新术语分类信息")
    @PutMapping("/terminology-categories/{id}")
    public Result<TerminologyCategory> updateCategory(@PathVariable Long id, @RequestBody TerminologyCategory request) {
        TerminologyCategory category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("分类不存在: " + id));

        category.setName(request.getName());
        category.setEnglishName(request.getEnglishName());
        category.setDescription(request.getDescription());
        category.setParentId(request.getParentId());
        category.setSortOrder(request.getSortOrder());

        category = categoryRepository.save(category);
        return Result.success(category);
    }

    @Operation(summary = "删除术语分类", description = "删除术语分类（软删除）")
    @DeleteMapping("/terminology-categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        TerminologyCategory category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("分类不存在: " + id));

        long terminologyCount = categoryRepository.countActiveTerminologiesByCategoryId(id);
        if (terminologyCount > 0) {
            throw new RuntimeException("该分类下存在术语，无法删除");
        }

        category.setIsActive(false);
        categoryRepository.save(category);
        return Result.success();
    }

    // ==================== 术语管理 ====================

    @Operation(summary = "搜索术语", description = "搜索医学术语")
    @GetMapping("/terminologies/search")
    public Result<Page<Terminology>> searchTerminologies(
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "是否激活") @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Terminology> terminologies = terminologyRepository.searchTerminologies(categoryId, keyword, isActive, pageable);
        return Result.success(terminologies);
    }

    @Operation(summary = "获取术语详情", description = "根据ID获取术语详情")
    @GetMapping("/terminologies/{id}")
    public Result<Terminology> getTerminology(@PathVariable Long id) {
        Terminology terminology = terminologyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("术语不存在: " + id));
        return Result.success(terminology);
    }

    @Operation(summary = "按分类获取术语", description = "获取指定分类下的所有术语")
    @GetMapping("/terminologies/category/{categoryId}")
    public Result<List<Terminology>> getTerminologiesByCategory(@PathVariable Long categoryId) {
        List<Terminology> terminologies = terminologyRepository.findByCategoryId(categoryId);
        return Result.success(terminologies);
    }

    @Operation(summary = "创建术语", description = "创建新的医学术语")
    @PostMapping("/terminologies")
    public Result<Terminology> createTerminology(@RequestBody Terminology terminology) {
        if (terminologyRepository.existsByCode(terminology.getCode())) {
            throw new RuntimeException("术语编码已存在: " + terminology.getCode());
        }
        terminology = terminologyRepository.save(terminology);
        return Result.success(terminology);
    }

    @Operation(summary = "更新术语", description = "更新术语信息")
    @PutMapping("/terminologies/{id}")
    public Result<Terminology> updateTerminology(@PathVariable Long id, @RequestBody Terminology request) {
        Terminology terminology = terminologyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("术语不存在: " + id));

        terminology.setName(request.getName());
        terminology.setEnglishName(request.getEnglishName());
        terminology.setAbbreviation(request.getAbbreviation());
        terminology.setDefinition(request.getDefinition());
        terminology.setDescription(request.getDescription());
        terminology.setIcdCode(request.getIcdCode());
        terminology.setSnomedCtId(request.getSnomedCtId());
        terminology.setLoincCode(request.getLoincCode());
        terminology.setSynonyms(request.getSynonyms());
        terminology.setRelatedTerms(request.getRelatedTerms());
        terminology.setAttributes(request.getAttributes());
        terminology.setIsStandard(request.getIsStandard());

        terminology = terminologyRepository.save(terminology);
        return Result.success(terminology);
    }

    @Operation(summary = "删除术语", description = "删除术语（软删除）")
    @DeleteMapping("/terminologies/{id}")
    public Result<Void> deleteTerminology(@PathVariable Long id) {
        Terminology terminology = terminologyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("术语不存在: " + id));
        terminology.setIsActive(false);
        terminologyRepository.save(terminology);
        return Result.success();
    }

    @Operation(summary = "批量导入术语", description = "批量导入医学术语")
    @PostMapping("/terminologies/batch")
    public Result<Map<String, Object>> batchImportTerminologies(@RequestBody List<Terminology> terminologies) {
        int successCount = 0;
        int failCount = 0;
        List<String> errors = new ArrayList<>();

        for (Terminology terminology : terminologies) {
            try {
                if (terminologyRepository.existsByCode(terminology.getCode())) {
                    errors.add("编码已存在: " + terminology.getCode());
                    failCount++;
                } else {
                    terminologyRepository.save(terminology);
                    successCount++;
                }
            } catch (Exception e) {
                errors.add("导入失败: " + terminology.getCode() + " - " + e.getMessage());
                failCount++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errors", errors);
        return Result.success(result);
    }

    // ==================== 标签管理 ====================

    @Operation(summary = "搜索标签", description = "搜索标签")
    @GetMapping("/tags/search")
    public Result<Page<Tag>> searchTags(
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "是否激活") @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Tag> tags = tagRepository.searchTags(categoryId, keyword, isActive, pageable);
        return Result.success(tags);
    }

    @Operation(summary = "获取所有激活标签", description = "获取所有激活状态的标签")
    @GetMapping("/tags/active")
    public Result<List<Tag>> getActiveTags() {
        List<Tag> tags = tagRepository.findByIsActiveTrue();
        return Result.success(tags);
    }

    @Operation(summary = "获取适用于特定实体类型的标签", description = "获取可用于指定实体类型的标签")
    @GetMapping("/tags/applicable/{entityType}")
    public Result<List<Tag>> getTagsByApplicableType(@PathVariable String entityType) {
        List<Tag> tags = tagRepository.findByApplicableTo(entityType);
        return Result.success(tags);
    }

    @Operation(summary = "创建标签", description = "创建新标签")
    @PostMapping("/tags")
    public Result<Tag> createTag(@RequestBody Tag tag) {
        if (tagRepository.existsByCode(tag.getCode())) {
            throw new RuntimeException("标签编码已存在: " + tag.getCode());
        }
        tag = tagRepository.save(tag);
        return Result.success(tag);
    }

    @Operation(summary = "更新标签", description = "更新标签信息")
    @PutMapping("/tags/{id}")
    public Result<Tag> updateTag(@PathVariable Long id, @RequestBody Tag request) {
        Tag tag = tagRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("标签不存在: " + id));

        tag.setName(request.getName());
        tag.setColor(request.getColor());
        tag.setIcon(request.getIcon());
        tag.setDescription(request.getDescription());

        tag = tagRepository.save(tag);
        return Result.success(tag);
    }

    @Operation(summary = "删除标签", description = "删除标签（软删除）")
    @DeleteMapping("/tags/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        Tag tag = tagRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("标签不存在: " + id));

        if (tag.getIsSystem()) {
            throw new RuntimeException("系统标签不能删除");
        }

        tag.setIsActive(false);
        tagRepository.save(tag);
        return Result.success();
    }
}

