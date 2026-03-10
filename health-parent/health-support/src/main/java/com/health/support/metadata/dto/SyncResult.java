package com.health.support.metadata.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 同步结果 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncResult {
    /**
     * 生成的SQL语句
     */
    private String sql;

    /**
     * 提示信息
     */
    private String message;
}
