package com.health.config.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * CDR模型实体类
 * Clinical Data Repository - 临床数据仓库模型
 */
@Data
@TableName("sys_cdr_model")
public class CdrModel implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型标识
     */
    private String modelCode;

    /**
     * CDR数据类型
     * PATIENT - 患者基本信息
     * LAB_RESULT - 检验结果
     * EXAM_REPORT - 检查报告
     * PRESCRIPTION - 处方信息
     * DIAGNOSIS - 诊断信息
     * PROCEDURE - 手术/操作
     * ALLERGY - 过敏信息
     * IMMUNIZATION - 免疫接种
     * VITAL_SIGN - 生命体征
     * MEDICATION - 用药记录
     */
    private String cdrType;

    /**
     * 数据来源
     * HIS - 医院信息系统
     * LIS - 实验室信息系统
     * PACS - 影像系统
     * EMR - 电子病历
     */
    private String dataSource;

    /**
     * 源表名
     */
    private String sourceTable;

    /**
     * 目标表名
     */
    private String targetTable;

    /**
     * FHIR资源类型（映射到FHIR标准）
     */
    private String fhirResourceType;

    /**
     * 模型描述
     */
    private String description;

    /**
     * ETL配置（JSON格式）
     */
    private String etlConfig;

    /**
     * 字段映射配置（JSON格式）
     */
    private String fieldMapping;

    /**
     * 数据校验规则（JSON格式）
     */
    private String validationRules;

    /**
     * 状态：draft-草稿,published-已发布,archived-已归档
     */
    private String status;

    /**
     * 版本号
     */
    private String version;

    /**
     * 同步频率（分钟）
     */
    private Integer syncFrequency;

    /**
     * 最后同步时间
     */
    private LocalDateTime lastSyncTime;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.UPDATE)
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;
}
