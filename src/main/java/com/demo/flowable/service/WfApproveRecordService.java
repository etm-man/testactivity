package com.demo.flowable.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.demo.flowable.entity.WfApproveRecord;

import java.util.Collection;
import java.util.List;

/**
 * 审批记录服务。
 */
public interface WfApproveRecordService extends IService<WfApproveRecord> {

    /**
     * 记录一条审批。
     */
    void record(String processInstanceId, String taskId, String taskName, String activityKey,
                String assignee, String assigneeName, String result, String opinion);

    /**
     * 查询某流程实例的全部审批记录（按时间正序）。
     */
    List<WfApproveRecord> listByInstance(String processInstanceId);

    /**
     * 查询某任务的审批记录。
     */
    List<WfApproveRecord> listByTask(String taskId);

    /**
     * 批量按任务 ID 查询审批记录。
     */
    List<WfApproveRecord> listByTaskIds(Collection<String> taskIds);
}
