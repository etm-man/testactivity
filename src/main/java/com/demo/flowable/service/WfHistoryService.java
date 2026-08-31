package com.demo.flowable.service;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.req.history.HistoryQueryReq;
import com.demo.flowable.res.history.HistoricActivityRes;
import com.demo.flowable.res.history.HistoricInstanceRes;
import com.demo.flowable.res.history.HistoricTaskRes;

import java.util.List;
import java.util.Map;

/**
 * 历史数据服务。
 */
public interface WfHistoryService {

    /**
     * 分页查询历史流程实例。
     */
    PageResult<HistoricInstanceRes> pageInstances(HistoryQueryReq req);

    /**
     * 分页查询历史任务（含审批意见）。
     */
    PageResult<HistoricTaskRes> pageTasks(HistoryQueryReq req);

    /**
     * 查询流程实例的活动轨迹。
     */
    List<HistoricActivityRes> activities(String processInstanceId);

    /**
     * 查询流程实例的历史变量。
     */
    Map<String, Object> variables(String processInstanceId);
}
