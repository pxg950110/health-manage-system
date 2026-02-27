package com.health.config.controller;

import com.health.common.dto.Result;
import com.health.config.dto.AiModelDTO;
import com.health.config.service.AiModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI模型管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/config/ai-models")
@Tag(name = "AI模型管理", description = "AI模型的配置、测试和监控")
public class AiModelController {

    @Autowired
    private AiModelService aiModelService;

    @PostMapping
    @Operation(summary = "创建AI模型")
    public Result<Long> create(@RequestBody AiModelDTO dto) {
        Long id = aiModelService.createAiModel(dto);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新AI模型")
    public Result<Void> update(@PathVariable Long id, @RequestBody AiModelDTO dto) {
        aiModelService.updateAiModel(id, dto);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取AI模型详情")
    public Result<AiModelDTO> getDetail(@PathVariable Long id) {
        AiModelDTO dto = aiModelService.getAiModelDetail(id);
        return Result.success(dto);
    }

    @GetMapping
    @Operation(summary = "获取AI模型列表")
    public Result<List<AiModelDTO>> list(
        @RequestParam(required = false) String modelType,
        @RequestParam(required = false) String status
    ) {
        // TODO: 实现列表查询
        return Result.success(null);
    }

    @PostMapping("/{id}/enable")
    @Operation(summary = "启用AI模型")
    public Result<Void> enable(@PathVariable Long id) {
        aiModelService.toggleModelStatus(id, "enabled");
        return Result.success();
    }

    @PostMapping("/{id}/disable")
    @Operation(summary = "禁用AI模型")
    public Result<Void> disable(@PathVariable Long id) {
        aiModelService.toggleModelStatus(id, "disabled");
        return Result.success();
    }

    @PostMapping("/{id}/test")
    @Operation(summary = "测试AI模型")
    public Result<String> test(
        @PathVariable Long id,
        @RequestBody String input
    ) {
        // TODO: 实现模型测试
        return Result.success("测试成功");
    }
}
