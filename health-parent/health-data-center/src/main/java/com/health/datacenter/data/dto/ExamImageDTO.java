package com.health.datacenter.data.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 检查影像信息DTO
 * 用于记录检查报告关联的影像信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamImageDTO {

    /**
     * 影像序列号
     */
    @NotBlank(message = "影像序列号不能为空")
    @Size(max = 50, message = "影像序列号长度不能超过50")
    private String seriesNo;

    /**
     * 影像类型（如：DICOM、JPG、PNG等）
     */
    @Size(max = 20, message = "影像类型长度不能超过20")
    private String imageType;

    /**
     * 影像描述
     */
    @Size(max = 200, message = "影像描述长度不能超过200")
    private String description;

    /**
     * 影像URL/访问路径
     */
    @Size(max = 500, message = "影像URL长度不能超过500")
    private String imageUrl;

    /**
     * 影像存储路径
     */
    @Size(max = 500, message = "影像存储路径长度不能超过500")
    private String storagePath;

    /**
     * 影像大小（字节）
     */
    private Long fileSize;

    /**
     * 影像宽度（像素）
     */
    private Integer width;

    /**
     * 影像高度（像素）
     */
    private Integer height;

    /**
     * 拍摄时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime captureTime;

    /**
     * 影像序号（同一序列中的序号）
     */
    private Integer sequenceNumber;

    /**
     * 是否为主影像
     */
    @Builder.Default
    private Boolean isPrimary = false;

    /**
     * 扩展数据（JSON格式）
     */
    private String extension;
}
