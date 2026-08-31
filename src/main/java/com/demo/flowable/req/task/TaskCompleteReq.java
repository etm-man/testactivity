package com.demo.flowable.req.task;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

/**
 * 完成任务请求（审批）。
 */
@Data
public class TaskCompleteReq {

    @NotBlank(message = "任务 ID 不能为空")
    private String taskId;

    /** 审批意见 */
    private String opinion;

    /** 审批结果：approve / reject（reject 会触发驳回逻辑） */
    private String result;

    /** 驳回目标节点 key（result=reject 时生效，缺省驳回到上一个用户任务） */
    private String targetActivityId;

    /** 流程变量 */
    private Map<String, Object> variables;

    /** 任务本地变量 */
    private Map<String, Object> localVariables;
}
