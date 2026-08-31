package com.demo.flowable.req.history;

import com.demo.flowable.common.result.PageReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 历史查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HistoryQueryReq extends PageReq {

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 key */
    private String processDefinitionKey;

    /** 办理人/指派人 */
    private String assignee;

    /** 发起人（流程发起人 username） */
    private String startedBy;

    /** 任务/流程名称（模糊） */
    private String name;

    /** 是否只看已结束 */
    private Boolean finished;
}
