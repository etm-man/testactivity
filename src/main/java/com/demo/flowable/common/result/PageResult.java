package com.demo.flowable.common.result;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 统一分页结果。
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResult<T> implements Serializable {

    private long total;
    private long pageNum;
    private long pageSize;
    private long pages;
    private List<T> list;

    public static <T> PageResult<T> empty(PageReq req) {
        return of(Collections.emptyList(), 0, req);
    }

    public static <T> PageResult<T> of(List<T> list, long total, PageReq req) {
        PageResult<T> r = new PageResult<>();
        r.setList(list);
        r.setTotal(total);
        r.setPageNum(req.getPageNum());
        r.setPageSize(req.getPageSize());
        r.setPages(total == 0 ? 0 : (total + req.getPageSize() - 1) / req.getPageSize());
        return r;
    }

    /** 由 MyBatis-Plus 分页对象转换 */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> r = new PageResult<>();
        r.setList(page.getRecords());
        r.setTotal(page.getTotal());
        r.setPageNum(page.getCurrent());
        r.setPageSize(page.getSize());
        r.setPages(page.getPages());
        return r;
    }
}
