package com.demo.flowable.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.demo.flowable.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 请假申请单（业务表单与流程实例关联）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("leave_apply")
public class LeaveApply extends BaseEntity {

    /** 流程实例 ID */
    private String processInstanceId;

    /** 申请人用户 ID（Flowable 用户 ID，即 username） */
    private String applyUserId;

    /** 申请人姓名 */
    private String applyUserName;

    /** 部门 ID */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 请假类型：personal / sick / annual */
    private String leaveType;

    /** 请假天数 */
    private BigDecimal days;

    /** 请假原因 */
    private String reason;

    /** 状态：0 草稿，1 审批中，2 通过，3 驳回，4 已撤销 */
    private Integer status;
}
