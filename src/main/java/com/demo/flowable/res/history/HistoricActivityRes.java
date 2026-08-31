package com.demo.flowable.res.history;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 历史活动（流程轨迹）响应。
 */
@Data
public class HistoricActivityRes {

    private String activityId;
    private String activityName;
    private String activityType;
    private String assignee;
    private String processInstanceId;
    private Long durationInMillis;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
