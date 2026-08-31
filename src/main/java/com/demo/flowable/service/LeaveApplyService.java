package com.demo.flowable.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.entity.LeaveApply;
import com.demo.flowable.req.leave.LeaveQueryReq;
import com.demo.flowable.req.leave.LeaveSubmitReq;
import com.demo.flowable.res.leave.LeaveRes;

/**
 * 请假申请服务。
 */
public interface LeaveApplyService extends IService<LeaveApply> {

    /**
     * 提交请假申请并启动流程实例。
     */
    LeaveRes submit(LeaveSubmitReq req);

    /**
     * 分页查询请假单。
     */
    PageResult<LeaveRes> page(LeaveQueryReq req);

    /**
     * 请假单详情。
     */
    LeaveRes detail(Long id);

    /**
     * 撤销请假（终止流程）。
     */
    void cancel(Long id);

    /**
     * 流程结束时将单据置为“已通过”。
     */
    void markApproved(String processInstanceId);
}
