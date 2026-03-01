package com.health.alert.vo;

import lombok.Data;

import java.util.List;

/**
 * 分页结果VO
 */
@Data
public class PageResult<T> {

    private List<T> records;

    private Long total;

    private Integer page;

    private Integer size;

    private Long totalPages;

    public static <T> PageResult<T> of(List<T> records, Long total, Integer page, Integer size) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(total);
        result.setPage(page);
        result.setSize(size);
        result.setTotalPages((total + size - 1) / size);
        return result;
    }
}
