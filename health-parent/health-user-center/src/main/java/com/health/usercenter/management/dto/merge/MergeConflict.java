package com.health.usercenter.management.dto.merge;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合并冲突
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MergeConflict {

    /**
     * 冲突字段名
     */
    private String field;

    /**
     * 字段中文标签
     */
    private String fieldLabel;

    /**
     * 主记录值
     */
    private Object masterValue;

    /**
     * 被合并记录值
     */
    private Object mergedValue;

    /**
     * 解决方案
     */
    private String resolution; // master, merged, manual
}
