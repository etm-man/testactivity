package com.demo.flowable.res.process;

import lombok.Data;

/**
 * 流程连线（SequenceFlow）信息。
 */
@Data
public class ProcessFlowRes {

    private String id;
    private String sourceRef;
    private String targetRef;

    /** 连线条件表达式（如 ${days > 3}），无条件为空 */
    private String condition;
}
