package com.health.usercenter.management.dto.merge;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合并回滚请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MergeRollbackRequest {

    @NotNull
    private Long logId;

    private String rollbackReason;
}
