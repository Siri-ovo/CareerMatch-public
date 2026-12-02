package com.career.entity;

import java.util.List;

/** 分页结果：当前页的数据 + 页码信息 */
public class PageBean<T> {

    private List<T> list;
    private int page;
    private int pageSize;
    private int total;

    public PageBean(List<T> list, int page, int pageSize, int total) {
        this.list = list;
        this.page = page;
        this.pageSize = pageSize;
        this.total = total;
    }

    public int getTotalPages() {
        return total == 0 ? 1 : (total + pageSize - 1) / pageSize;
    }

    /** 页码条显示的起始页：当前页前后各显示 2 页 */
    public int getBeginPage() {
        return Math.max(1, page - 2);
    }

    public int getEndPage() {
        return Math.min(getTotalPages(), page + 2);
    }

    public List<T> getList() {
        return list;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotal() {
        return total;
    }
}
