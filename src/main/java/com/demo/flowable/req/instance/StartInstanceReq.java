package com.demo.flowable.req.instance;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

/**
 * 启动流程实例请求。
 */
@Data
public class StartInstanceReq {

    /** 流程定义 key（与 processDefinitionId 二选一，key 优先） */
    private String processDefinitionKey;

    /** 流程定义 ID（精确版本） */
    private String processDefinitionId;

    /** 业务键（如请假单号） */
    private String businessKey;

    /** 发起人（默认取当前登录用户） */
    private String initiator;

    /** 流程变量 */
    private Map<String, Object> variables;
}
