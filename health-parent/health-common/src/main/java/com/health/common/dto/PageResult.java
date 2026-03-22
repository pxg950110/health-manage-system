package com.health.common.dto;

import java.util.List;

/**
 * 分页结果封装类
 */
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

    public PageResult() {}

    public PageResult(Integer page, Integer size, Long total, Integer totalPages, List<T> records, Boolean hasNext, Boolean hasPrevious) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = totalPages;
        this.records = records;
        this.hasNext = hasNext;
        this.hasPrevious = hasPrevious;
    }

    /**
     * 便捷构造函数
     */
    public PageResult(List<T> records, Long total, Integer page, Integer size) {
        this.page = page;
        this.size = size;
        this.total = total;
        this.records = records;
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        this.totalPages = totalPages;
        this.hasNext = page < totalPages;
        this.hasPrevious = page > 1;
    }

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
     * 简化版构建分页结果
     */
    public static <T> PageResult<T> success(List<T> records, Long total) {
        return of(1, records.size() > 0 ? records.size() : 10, total, records);
    }

    /**
     * 空分页结果
     */
    public static <T> PageResult<T> empty() {
        return of(1, 10, 0L, List.of());
    }

    // Getters and Setters
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
    public Long getTotal() { return total; }
    public void setTotal(Long total) { this.total = total; }
    public Integer getTotalPages() { return totalPages; }
    public void setTotalPages(Integer totalPages) { this.totalPages = totalPages; }
    public List<T> getRecords() { return records; }
    public void setRecords(List<T> records) { this.records = records; }
    public Boolean getHasNext() { return hasNext; }
    public void setHasNext(Boolean hasNext) { this.hasNext = hasNext; }
    public Boolean getHasPrevious() { return hasPrevious; }
    public void setHasPrevious(Boolean hasPrevious) { this.hasPrevious = hasPrevious; }
}
