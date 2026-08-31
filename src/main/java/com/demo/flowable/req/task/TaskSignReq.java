package com.demo.flowable.req.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 加签 / 减签请求（维护任务候选人）。
 */
@Data
public class TaskSignReq {

    @NotBlank(message = "任务 ID 不能为空")
    private String taskId;

    /** 加签/减签的用户 ID 列表 */
    @NotEmpty(message = "用户不能为空")
    private List<String> userIds;
}
