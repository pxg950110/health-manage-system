package com.health.health.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果封装类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 数据列表
     */
    private List<T> records;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 构建分页结果
     */
    public static <T> PageResult<T> of(Integer page, Integer size, Long total, List<T> records) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.setTotal(total);
        pageResult.setRecords(records);

        int totalPages = (int) Math.ceil((double) total / size);
        pageResult.setTotalPages(totalPages);
        pageResult.setHasNext(page < totalPages);
        pageResult.setHasPrevious(page > 1);

        return pageResult;
    }

    /**
     * 空分页结果
     */
    public static <T> PageResult<T> empty() {
        return of(1, 10, 0L, List.of());
    }
}
