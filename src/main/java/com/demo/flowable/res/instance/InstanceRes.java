package com.demo.flowable.res.instance;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 流程实例响应。
 */
@Data
public class InstanceRes {

    private String id;
    private String processDefinitionId;
    private String processDefinitionKey;
    private String processDefinitionName;
    private String name;
    private String businessKey;
    private String startedBy;
    private boolean suspended;
    private boolean ended;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 当前活动节点 ID */
    private List<String> activeActivityIds;
}
