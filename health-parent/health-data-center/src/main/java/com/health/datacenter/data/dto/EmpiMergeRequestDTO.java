package com.health.datacenter.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * EMPI合并请求DTO
 * 用于EMPI记录合并操作的请求参数
 */
@Data
public class EmpiMergeRequestDTO {

    /**
     * 主EMPI ID（合并后保留的记录）
     */
    @NotNull(message = "主EMPI ID不能为空")
    private Long masterEmpiId;

    /**
     * 被合并的EMPI ID（将被合并到主记录的记录）
     */
    @NotNull(message = "被合并EMPI ID不能为空")
    private Long mergedEmpiId;

    /**
     * 合并原因
     */
    @NotBlank(message = "合并原因不能为空")
    private String mergeReason;

    /**
     * 合并操作人员ID
     */
    private Long operatorId;

    /**
     * 合并操作人员姓名
     */
    private String operatorName;

    /**
     * 是否强制合并（忽略相似度检查）
     */
    private Boolean forceMerge = false;

    /**
     * 预期的相似度阈值（低于此值需要强制合并标志）
     */
    private Double confidenceThreshold = 0.8;
}
