package com.demo.flowable.service;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.req.task.TaskCompleteReq;
import com.demo.flowable.req.task.TaskDelegateReq;
import com.demo.flowable.req.task.TaskQueryReq;
import com.demo.flowable.req.task.TaskRejectReq;
import com.demo.flowable.req.task.TaskSignReq;
import com.demo.flowable.req.task.TaskTransferReq;
import com.demo.flowable.res.task.TaskDetailRes;
import com.demo.flowable.res.task.TaskRes;

/**
 * 任务服务（待办 / 已办 / 认领 / 委派 / 转办 / 驳回 / 加减签 / 完成）。
 */
public interface WfTaskService {

    /**
     * 分页查询当前用户的待办任务。
     */
    PageResult<TaskRes> pageTodo(TaskQueryReq req);

    /**
     * 分页查询当前用户的已办任务。
     */
    PageResult<TaskRes> pageDone(TaskQueryReq req);

    /**
     * 任务详情（含变量、候选人、审批记录）。
     */
    TaskDetailRes detail(String taskId);

    /**
     * 认领任务（当前用户认领候选任务）。
     */
    void claim(String taskId);

    /**
     * 取消认领。
     */
    void unclaim(String taskId);

    /**
     * 完成任务（含审批意见与结果；result=reject 触发驳回）。
     */
    void complete(TaskCompleteReq req);

    /**
     * 转办（改派给他人）。
     */
    void transfer(TaskTransferReq req);

    /**
     * 委派（委托他人代办，可 resolve 收回）。
     */
    void delegate(TaskDelegateReq req);

    /**
     * 解决委派（被委派人完成后交回）。
     */
    void resolve(String taskId);

    /**
     * 驳回（退回上一节点 / 发起人 / 指定节点）。
     */
    void reject(TaskRejectReq req);

    /**
     * 加签（为任务增加候选人）。
     */
    void addSign(TaskSignReq req);

    /**
     * 减签（移除任务候选人）。
     */
    void reduceSign(TaskSignReq req);
}
