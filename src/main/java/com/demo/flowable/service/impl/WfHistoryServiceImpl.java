package com.demo.flowable.service.impl;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.util.DateUtil;
import com.demo.flowable.entity.WfApproveRecord;
import com.demo.flowable.req.history.HistoryQueryReq;
import com.demo.flowable.res.history.HistoricActivityRes;
import com.demo.flowable.res.history.HistoricInstanceRes;
import com.demo.flowable.res.history.HistoricTaskRes;
import com.demo.flowable.service.SysUserService;
import com.demo.flowable.service.WfApproveRecordService;
import com.demo.flowable.service.WfHistoryService;
import lombok.RequiredArgsConstructor;
import org.flowable.engine.HistoryService;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 历史数据服务实现。
 */
@Service
@RequiredArgsConstructor
public class WfHistoryServiceImpl implements WfHistoryService {

    private final HistoryService historyService;
    private final WfApproveRecordService approveRecordService;
    private final SysUserService userService;

    @Override
    public PageResult<HistoricInstanceRes> pageInstances(HistoryQueryReq req) {
        var query = historyService.createHistoricProcessInstanceQuery();
        if (req.getProcessInstanceId() != null && !req.getProcessInstanceId().isBlank()) {
            query.processInstanceId(req.getProcessInstanceId());
        }
        if (req.getProcessDefinitionKey() != null && !req.getProcessDefinitionKey().isBlank()) {
            query.processDefinitionKey(req.getProcessDefinitionKey());
        }
        if (req.getName() != null && !req.getName().isBlank()) {
            query.processInstanceNameLike("%" + req.getName() + "%");
        }
        if (req.getStartedBy() != null && !req.getStartedBy().isBlank()) {
            query.startedBy(req.getStartedBy());
        }
        if (Boolean.TRUE.equals(req.getFinished())) {
            query.finished();
        } else if (Boolean.FALSE.equals(req.getFinished())) {
            query.unfinished();
        }
        long total = query.count();
        List<HistoricProcessInstance> list = query.orderByProcessInstanceStartTime().desc()
                .listPage((req.getPageNum() - 1) * req.getPageSize(), req.getPageSize());
        return PageResult.of(list.stream().map(this::toInstanceRes).toList(), total, req);
    }

    @Override
    public PageResult<HistoricTaskRes> pageTasks(HistoryQueryReq req) {
        var query = historyService.createHistoricTaskInstanceQuery();
        if (req.getProcessInstanceId() != null && !req.getProcessInstanceId().isBlank()) {
            query.processInstanceId(req.getProcessInstanceId());
        }
        if (req.getProcessDefinitionKey() != null && !req.getProcessDefinitionKey().isBlank()) {
            query.processDefinitionKey(req.getProcessDefinitionKey());
        }
        if (req.getAssignee() != null && !req.getAssignee().isBlank()) {
            query.taskAssignee(req.getAssignee());
        }
        if (req.getName() != null && !req.getName().isBlank()) {
            query.taskNameLike("%" + req.getName() + "%");
        }
        if (Boolean.TRUE.equals(req.getFinished())) {
            query.finished();
        } else if (Boolean.FALSE.equals(req.getFinished())) {
            query.unfinished();
        }
        long total = query.count();
        List<HistoricTaskInstance> list = query.orderByHistoricTaskInstanceEndTime().desc()
                .listPage((req.getPageNum() - 1) * req.getPageSize(), req.getPageSize());

        // 批量填充审批意见与姓名
        List<String> taskIds = list.stream().map(HistoricTaskInstance::getId).toList();
        Map<String, WfApproveRecord> recordMap = approveRecordService.listByTaskIds(taskIds).stream()
                .collect(Collectors.toMap(WfApproveRecord::getTaskId, Function.identity(), (a, b) -> a));
        List<String> assignees = list.stream().map(HistoricTaskInstance::getAssignee)
                .filter(a -> a != null).distinct().toList();
        Map<String, String> nameMap = userService.getRealNameMap(assignees);

        List<HistoricTaskRes> res = list.stream().map(h -> {
            HistoricTaskRes r = toTaskRes(h);
            WfApproveRecord record = recordMap.get(h.getId());
            if (record != null) {
                r.setResult(record.getResult());
                r.setOpinion(record.getOpinion());
            }
            r.setAssigneeName(nameMap.get(h.getAssignee()));
            return r;
        }).toList();
        return PageResult.of(res, total, req);
    }

    @Override
    public List<HistoricActivityRes> activities(String processInstanceId) {
        return historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime().asc()
                .list().stream().map(this::toActivityRes).toList();
    }

    @Override
    public Map<String, Object> variables(String processInstanceId) {
        Map<String, Object> vars = new LinkedHashMap<>();
        for (HistoricVariableInstance v : historyService.createHistoricVariableInstanceQuery()
                .processInstanceId(processInstanceId).list()) {
            vars.put(v.getVariableName(), v.getValue());
        }
        return vars;
    }

    private HistoricInstanceRes toInstanceRes(HistoricProcessInstance h) {
        HistoricInstanceRes res = new HistoricInstanceRes();
        res.setId(h.getId());
        res.setProcessDefinitionId(h.getProcessDefinitionId());
        res.setProcessDefinitionKey(h.getProcessDefinitionKey());
        res.setProcessDefinitionName(h.getProcessDefinitionName());
        res.setBusinessKey(h.getBusinessKey());
        res.setStartedBy(h.getStartUserId());
        res.setEnded(h.getEndTime() != null);
        res.setDeleteReason(h.getDeleteReason());
        res.setDurationInMillis(h.getDurationInMillis());
        res.setStartTime(DateUtil.toLocalDateTime(h.getStartTime()));
        res.setEndTime(DateUtil.toLocalDateTime(h.getEndTime()));
        return res;
    }

    private HistoricTaskRes toTaskRes(HistoricTaskInstance h) {
        HistoricTaskRes res = new HistoricTaskRes();
        res.setId(h.getId());
        res.setName(h.getName());
        res.setAssignee(h.getAssignee());
        res.setProcessInstanceId(h.getProcessInstanceId());
        res.setTaskDefinitionKey(h.getTaskDefinitionKey());
        res.setDeleteReason(h.getDeleteReason());
        res.setDurationInMillis(h.getDurationInMillis());
        res.setStartTime(DateUtil.toLocalDateTime(h.getCreateTime()));
        res.setEndTime(DateUtil.toLocalDateTime(h.getEndTime()));
        return res;
    }

    private HistoricActivityRes toActivityRes(HistoricActivityInstance a) {
        HistoricActivityRes res = new HistoricActivityRes();
        res.setActivityId(a.getActivityId());
        res.setActivityName(a.getActivityName());
        res.setActivityType(a.getActivityType());
        res.setAssignee(a.getAssignee());
        res.setProcessInstanceId(a.getProcessInstanceId());
        res.setDurationInMillis(a.getDurationInMillis());
        res.setStartTime(DateUtil.toLocalDateTime(a.getStartTime()));
        res.setEndTime(DateUtil.toLocalDateTime(a.getEndTime()));
        return res;
    }
}
