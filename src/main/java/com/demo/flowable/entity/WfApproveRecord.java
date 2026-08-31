package com.demo.flowable.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.demo.flowable.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 流程审批记录。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_approve_record")
public class WfApproveRecord extends BaseEntity {

    /** 流程实例 ID */
    private String processInstanceId;

    /** 任务 ID */
    private String taskId;

    /** 任务名称 */
    private String taskName;

    /** 活动节点 key */
    private String activityKey;

    /** 审批人用户 ID */
    private String assignee;

    /** 审批人姓名 */
    private String assigneeName;

    /** 审批结果：approve / reject */
    private String result;

    /** 审批意见 */
    private String opinion;
}
