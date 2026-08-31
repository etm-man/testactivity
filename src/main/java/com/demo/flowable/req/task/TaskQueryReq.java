package com.demo.flowable.req.task;

import com.demo.flowable.common.result.PageReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TaskQueryReq extends PageReq {

    /** 任务名称（模糊） */
    private String name;

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 key */
    private String processDefinitionKey;

    /** 指派人 */
    private String assignee;

    /** 候选人 */
    private String candidateUser;

    /** 候选组 */
    private String candidateGroup;

    /** 是否已挂起 */
    private Boolean suspended;
}
