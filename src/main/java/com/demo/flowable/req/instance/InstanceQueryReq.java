package com.demo.flowable.req.instance;

import com.demo.flowable.common.result.PageReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 流程实例查询请求（运行中实例）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InstanceQueryReq extends PageReq {

    /** 流程实例 ID */
    private String processInstanceId;

    /** 流程定义 key */
    private String processDefinitionKey;

    /** 业务键 */
    private String businessKey;

    /** 发起人 */
    private String startedBy;

    /** 挂起状态 */
    private Boolean suspended;
}
