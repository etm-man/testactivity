package com.demo.flowable.res.process;

import lombok.Data;

import java.util.List;

/**
 * 流程步骤详情（节点 + 连线）。
 */
@Data
public class ProcessStepsRes {

    /** 节点列表（开始/用户任务/网关/结束） */
    private List<ProcessNodeRes> nodes;

    /** 连线列表（含条件表达式） */
    private List<ProcessFlowRes> flows;
}
