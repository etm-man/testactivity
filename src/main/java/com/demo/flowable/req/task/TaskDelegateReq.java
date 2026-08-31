package com.demo.flowable.req.task;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 委派请求（委托他人代办，可收回）。
 */
@Data
public class TaskDelegateReq {

    @NotBlank(message = "任务 ID 不能为空")
    private String taskId;

    @NotBlank(message = "被委派人不能为空")
    private String delegateUser;
}
