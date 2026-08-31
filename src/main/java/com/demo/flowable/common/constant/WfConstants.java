package com.demo.flowable.common.constant;

/**
 * 流程系统常量。
 */
public final class WfConstants {

    private WfConstants() {
    }

    /** 请假流程定义 key */
    public static final String LEAVE_PROCESS_KEY = "leaveProcess";

    // ---------- 流程变量 ----------
    /** 发起人用户 ID */
    public static final String VAR_INITIATOR = "initiator";
    /** 请假天数 */
    public static final String VAR_DAYS = "days";
    /** 请假原因 */
    public static final String VAR_REASON = "reason";
    /** 审批结果：approve / reject */
    public static final String VAR_APPROVE_RESULT = "approveResult";
    /** 审批意见 */
    public static final String VAR_APPROVE_OPINION = "approveOpinion";
    /** 驳回目标节点 key */
    public static final String VAR_REJECT_TARGET = "rejectTarget";

    // ---------- 候选组（角色） ----------
    public static final String GROUP_EMPLOYEE = "employee";
    public static final String GROUP_MANAGER = "manager";
    public static final String GROUP_HR = "hr";

    // ---------- 审批结果 ----------
    public static final String APPROVE = "approve";
    public static final String REJECT = "reject";
}
