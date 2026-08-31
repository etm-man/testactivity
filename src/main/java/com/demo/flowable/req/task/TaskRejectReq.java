package com.demo.flowable.req.task;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 驳回请求（退回上一节点 / 发起人 / 指定节点）。
 */
@Data
public class TaskRejectReq {

    @NotBlank(message = "任务 ID 不能为空")
    private String taskId;

    /** 驳回意见 */
    private String opinion;

    /** 目标节点 key（缺省驳回到上一个用户任务） */
    private String targetActivityId;
}
