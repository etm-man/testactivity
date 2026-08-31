package com.demo.flowable.res.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务响应。
 */
@Data
public class TaskRes {

    private String id;
    private String name;
    private String assignee;
    private String owner;
    private String processInstanceId;
    private String processDefinitionId;

    /** 所属流程定义 key */
    private String processDefinitionKey;

    /** 所属流程定义名称 */
    private String processDefinitionName;

    private String taskDefinitionKey;
    private int priority;
    private boolean suspended;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;
}
