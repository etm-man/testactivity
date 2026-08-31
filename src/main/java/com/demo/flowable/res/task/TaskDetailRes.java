package com.demo.flowable.res.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务详情响应。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TaskDetailRes extends TaskRes {

    /** 指派/候选人姓名 */
    private String assigneeName;

    /** 流程变量 */
    private Map<String, Object> variables;

    /** 候选人用户 ID 列表 */
    private List<String> candidateUsers;

    /** 候选组 ID 列表 */
    private List<String> candidateGroups;

    /** 审批记录 */
    private List<ApproveRecordItem> approveRecords;

    @Data
    public static class ApproveRecordItem {
        private String assignee;
        private String assigneeName;
        private String result;
        private String opinion;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createTime;
    }
}
