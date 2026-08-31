package com.demo.flowable.common.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一分页请求参数。
 *
 * <p>配合 {@code @ModelAttribute} 接收 GET 请求的分页参数。</p>
 */
@Data
public class PageReq implements Serializable {

    /** 页码，从 1 开始 */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    public int getPageNum() {
        return (pageNum == null || pageNum < 1) ? 1 : pageNum;
    }

    public int getPageSize() {
        return (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 500);
    }

    /** MyBatis-Plus 分页偏移量 */
    public long getOffset() {
        return (long) (getPageNum() - 1) * getPageSize();
    }
}
