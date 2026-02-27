package com.health.config.controller;

import com.health.common.dto.Result;
import com.health.config.dto.TableModelDTO;
import com.health.config.service.TableModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 表模型管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/config/table-models")
@Tag(name = "表模型管理", description = "表模型的增删改查和发布")
public class TableModelController {

    @Autowired
    private TableModelService tableModelService;

    @PostMapping
    @Operation(summary = "创建表模型")
    public Result<Long> create(@RequestBody TableModelDTO dto) {
        Long id = tableModelService.createTableModel(dto);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新表模型")
    public Result<Void> update(@PathVariable Long id, @RequestBody TableModelDTO dto) {
        tableModelService.updateTableModel(id, dto);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取表模型详情")
    public Result<TableModelDTO> getDetail(@PathVariable Long id) {
        TableModelDTO dto = tableModelService.getTableModelDetail(id);
        return Result.success(dto);
    }

    @GetMapping
    @Operation(summary = "获取表模型列表")
    public Result<List<TableModelDTO>> list(
        @RequestParam(required = false) String moduleCode,
        @RequestParam(required = false) String status
    ) {
        // TODO: 实现列表查询
        return Result.success(null);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布表模型")
    public Result<Void> publish(@PathVariable Long id) {
        tableModelService.publishTableModel(id, "system");
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除表模型")
    public Result<Void> delete(@PathVariable Long id) {
        tableModelService.removeById(id);
        return Result.success();
    }
}
