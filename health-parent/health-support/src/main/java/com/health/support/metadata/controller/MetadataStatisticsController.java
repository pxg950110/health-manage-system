package com.health.support.metadata.controller;

import com.health.support.metadata.common.Result;
import com.health.support.metadata.dto.TableStatisticsDTO;
import com.health.support.metadata.service.MetadataTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 元数据统计 Controller - 单独的控制器避免路径冲突
 */
@Tag(name = "元数据统计", description = "元数据统计相关接口")
@RestController
@RequestMapping("/api/metadata/stats")
@RequiredArgsConstructor
public class MetadataStatisticsController {

    private final MetadataTableService tableService;

    /**
     * 获取表统计信息
     */
    @Operation(summary = "获取表统计信息")
    @GetMapping("/tables")
    public Result<TableStatisticsDTO> getTableStatistics() {
        TableStatisticsDTO statistics = tableService.getStatistics();
        return Result.success(statistics);
    }
}
