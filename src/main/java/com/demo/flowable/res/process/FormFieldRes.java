package com.demo.flowable.res.process;

import lombok.Data;

/**
 * 发起表单字段（由流程 startEvent 的 flowable:formProperty 定义）。
 */
@Data
public class FormFieldRes {

    /** 字段 id（同时作为流程变量名） */
    private String id;

    /** 字段显示名 */
    private String name;

    /** 字段类型：string / number / boolean / date / textarea */
    private String type;

    /** 是否必填 */
    private boolean required;
}
