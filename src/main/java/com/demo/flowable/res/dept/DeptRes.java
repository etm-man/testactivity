package com.demo.flowable.res.dept;

import lombok.Data;

/**
 * 部门响应。
 */
@Data
public class DeptRes {

    private Long id;
    private String name;
    private String code;
    private Integer sort;
    private String remark;
}
