package com.health.usercenter.management.dto.merge;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 重复患者组DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateGroupDTO {

    /**
     * 组ID
     */
    private String groupId;

    /**
     * 匹配置信度分数
     */
    private Double matchScore;

    /**
     * 匹配原因
     */
    private String matchReason;

    /**
     * 匹配的字段
     */
    private List<String> matchedFields;

    /**
     * 组内患者列表
     */
    private List<PatientMatchDTO> patients;
}
