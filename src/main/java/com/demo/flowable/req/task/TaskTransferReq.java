package com.demo.flowable.req.task;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 转办请求（将任务改派给他人）。
 */
@Data
public class TaskTransferReq {

    @NotBlank(message = "任务 ID 不能为空")
    private String taskId;

    @NotBlank(message = "转办人不能为空")
    private String assignee;

    /** 转办意见 */
    private String opinion;
}
