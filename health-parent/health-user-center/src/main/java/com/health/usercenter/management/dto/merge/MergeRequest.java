package com.health.usercenter.management.dto.merge;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 合并请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MergeRequest {

    /**
     * 主患者ID
     */
    @NotNull
    private Long masterPatientId;

    /**
     * 被合并患者ID列表
     */
    @NotEmpty
    private List<Long> mergedPatientIds;

    /**
     * 合并原因
     */
    private String mergeReason;

    /**
     * 合并策略
     */
    private MergeStrategy strategy = MergeStrategy.MASTER_WINS;
}
