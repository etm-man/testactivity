package com.demo.flowable.req.dept;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 部门新增/编辑请求。
 */
@Data
public class DeptSaveReq {

    @NotBlank(message = "部门名称不能为空")
    private String name;

    @NotBlank(message = "部门编码不能为空")
    private String code;

    private Integer sort;

    private String remark;
}
