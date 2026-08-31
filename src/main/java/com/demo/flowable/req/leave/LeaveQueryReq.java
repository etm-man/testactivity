package com.demo.flowable.req.leave;

import com.demo.flowable.common.result.PageReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 请假查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LeaveQueryReq extends PageReq {

    /** 状态：1 审批中，2 已通过，4 已撤销 */
    private Integer status;

    /** 申请人 */
    private String applyUserId;
}
