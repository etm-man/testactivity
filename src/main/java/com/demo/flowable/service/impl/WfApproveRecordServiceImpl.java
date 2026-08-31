package com.demo.flowable.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.demo.flowable.entity.WfApproveRecord;
import com.demo.flowable.mapper.WfApproveRecordMapper;
import com.demo.flowable.service.WfApproveRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 审批记录服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfApproveRecordServiceImpl extends ServiceImpl<WfApproveRecordMapper, WfApproveRecord>
        implements WfApproveRecordService {

    @Override
    public void record(String processInstanceId, String taskId, String taskName, String activityKey,
                       String assignee, String assigneeName, String result, String opinion) {
        WfApproveRecord record = new WfApproveRecord();
        record.setProcessInstanceId(processInstanceId);
        record.setTaskId(taskId);
        record.setTaskName(taskName);
        record.setActivityKey(activityKey);
        record.setAssignee(assignee);
        record.setAssigneeName(assigneeName);
        record.setResult(result);
        record.setOpinion(opinion);
        save(record);
    }

    @Override
    public List<WfApproveRecord> listByInstance(String processInstanceId) {
        return lambdaQuery()
                .eq(WfApproveRecord::getProcessInstanceId, processInstanceId)
                .orderByAsc(WfApproveRecord::getId)
                .list();
    }

    @Override
    public List<WfApproveRecord> listByTask(String taskId) {
        return lambdaQuery()
                .eq(WfApproveRecord::getTaskId, taskId)
                .orderByAsc(WfApproveRecord::getId)
                .list();
    }

    @Override
    public List<WfApproveRecord> listByTaskIds(java.util.Collection<String> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .in(WfApproveRecord::getTaskId, taskIds)
                .orderByAsc(WfApproveRecord::getId)
                .list();
    }
}
