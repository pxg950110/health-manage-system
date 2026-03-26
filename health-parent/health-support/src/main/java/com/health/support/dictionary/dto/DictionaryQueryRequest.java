package com.health.support.dictionary.dto;

import com.health.support.dictionary.enums.DictionaryStatus;
import com.health.support.dictionary.enums.DictionaryType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数据字典查询请求 DTO
 * <p>
 * 用于封装数据字典查询条件，支持分页和多种筛选条件。
 * </p>
 *
 * @author health-system
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictionaryQueryRequest {

    /**
     * 字典编码（支持模糊查询）
     */
    @Size(max = 64, message = "字典编码长度不能超过64")
    private String code;

    /**
     * 字典名称（支持模糊查询）
     */
    @Size(max = 128, message = "字典名称长度不能超过128")
    private String name;

    /**
     * 字典类型
     */
    private DictionaryType type;

    /**
     * 字典状态
     */
    private DictionaryStatus status;

    /**
     * 父级字典编码
     */
    @Size(max = 64, message = "父级字典编码长度不能超过64")
    private String parentCode;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 是否启用（用于查询条目）
     */
    private Boolean isEnabled;

    /**
     * 关键词（用于同时匹配编码和名称）
     */
    @Size(max = 128, message = "关键词长度不能超过128")
    private String keyword;

    /**
     * 创建人
     */
    @Size(max = 64, message = "创建人长度不能超过64")
    private String createdBy;

    /**
     * 页码（从1开始）
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    @Min(value = 1, message = "每页数量必须大于0")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String sortField = "createdAt";

    /**
     * 排序方向（ASC/DESC）
     */
    private String sortOrder = "DESC";

    /**
     * 是否包含条目数据
     */
    private Boolean includeEntries = false;

    /**
     * 是否仅查询根级字典（parentCode为空）
     */
    private Boolean rootOnly = false;

    /**
     * 计算偏移量
     *
     * @return 偏移量
     */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
