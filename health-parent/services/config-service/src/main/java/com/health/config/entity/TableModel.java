package com.health.config.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表模型实体类
 */
@Data
@TableName("sys_table_model")
public class TableModel implements Serializable {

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
     * 所属模块
     */
    private String moduleCode;

    /**
     * 数据库表名
     */
    private String tableName;

    /**
     * 模型描述
     */
    private String description;

    /**
     * 状态：draft-草稿,published-已发布,archived-已归档
     */
    private String status;

    /**
     * 版本号
     */
    private String version;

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
     * 发布人
     */
    private String publishedBy;

    /**
     * 发布时间
     */
    private LocalDateTime publishedTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDeleted;
}
