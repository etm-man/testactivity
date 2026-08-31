package com.demo.flowable.res.history;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 历史任务响应。
 */
@Data
public class HistoricTaskRes {

    private String id;
    private String name;
    private String assignee;
    private String assigneeName;
    private String processInstanceId;
    private String taskDefinitionKey;
    private String deleteReason;
    private Long durationInMillis;

    /** 审批结果（approve/reject） */
    private String result;

    /** 审批意见 */
    private String opinion;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
