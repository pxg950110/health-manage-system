package com.health.datacenter.standard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据导出结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExportResult {
    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 记录数
     */
    private Integer recordCount;

    /**
     * 校验和
     */
    private String checksum;

    /**
     * 导出时间
     */
    private LocalDateTime exportTime;

    /**
     * 下载URL
     */
    private String downloadUrl;
}
