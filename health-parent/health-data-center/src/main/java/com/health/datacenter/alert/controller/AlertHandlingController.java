package com.health.datacenter.alert.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.health.datacenter.alert.dto.AlertHandlingRequest;
import com.health.datacenter.alert.entity.AlertHandling;
import com.health.datacenter.alert.service.AlertHandlingService;
import com.health.datacenter.alert.vo.AlertHandlingVO;
import com.health.datacenter.alert.vo.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预警处理Controller
 */
@RestController
@RequestMapping("/api/handlings")
@RequiredArgsConstructor
@Tag(name = "预警处理管理", description = "预警处理记录相关接口")
public class AlertHandlingController {
    private static final Logger log = LoggerFactory.getLogger(AlertHandlingController.class);

    private final AlertHandlingService handlingService;

    @PostMapping
    @Operation(summary = "创建处理记录", description = "创建预警处理记录")
    public ApiResponse<AlertHandlingVO> createHandling(
            @Valid @RequestBody AlertHandlingRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "0") Long userId,
            @RequestHeader(value = "X-User-Name", defaultValue = "System") String userName) {
        AlertHandling handling = handlingService.createHandling(request, userId, userName);
        return ApiResponse.success(handlingService.toVO(handling));
    }

    @GetMapping("/alert/{alertId}")
    @Operation(summary = "获取预警处理记录", description = "获取指定预警的所有处理记录")
    public ApiResponse<List<AlertHandlingVO>> getHandlingsByAlert(
            @Parameter(description = "预警ID") @PathVariable Long alertId) {
        return ApiResponse.success(handlingService.getHandlingsByAlertId(alertId));
    }

    @GetMapping("/handler/{handledBy}")
    @Operation(summary = "获取处理人的处理记录", description = "获取指定处理人的所有处理记录")
    public ApiResponse<List<AlertHandlingVO>> getHandlingsByHandler(
            @Parameter(description = "处理人ID") @PathVariable Long handledBy) {
        return ApiResponse.success(handlingService.getHandlingsByHandledBy(handledBy));
    }

    @GetMapping("/pending-followups")
    @Operation(summary = "获取待跟进记录", description = "获取需要跟进的处理记录")
    public ApiResponse<List<AlertHandlingVO>> getPendingFollowUps() {
        return ApiResponse.success(handlingService.getPendingFollowUps());
    }
}
