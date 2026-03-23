package com.health.usercenter.management.dto.merge;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 重复患者检测请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateCheckRequest {

    /**
     * 指定患者ID列表，为空则检查全部
     */
    private List<Long> patientIds;

    /**
     * 匹配阈值(0-1)，默认0.8
     */
    private Double threshold = 0.8;

    /**
     * 匹配字段列表
     */
    private List<String> matchFields;

    /**
     * 检测模式
     */
    private String mode = "auto"; // auto, manual
}
