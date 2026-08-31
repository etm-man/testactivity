package com.demo.flowable.service;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.req.instance.InstanceQueryReq;
import com.demo.flowable.req.instance.StartInstanceReq;
import com.demo.flowable.res.instance.InstanceRes;

/**
 * 流程实例服务。
 */
public interface WfInstanceService {

    /**
     * 启动流程实例。
     */
    InstanceRes start(StartInstanceReq req);

    /**
     * 分页查询运行中的流程实例。
     */
    PageResult<InstanceRes> page(InstanceQueryReq req);

    /**
     * 实例详情（含当前活动节点）。
     */
    InstanceRes detail(String processInstanceId);

    /**
     * 挂起流程实例。
     */
    void suspend(String processInstanceId);

    /**
     * 激活流程实例。
     */
    void activate(String processInstanceId);

    /**
     * 终止流程实例（删除运行实例，保留历史）。
     */
    void terminate(String processInstanceId, String reason);

    /**
     * 删除流程实例（级联删除历史）。
     */
    void delete(String processInstanceId, String reason);

    /**
     * 生成实例流程图（高亮当前活动节点）。
     */
    byte[] getDiagram(String processInstanceId);
}
