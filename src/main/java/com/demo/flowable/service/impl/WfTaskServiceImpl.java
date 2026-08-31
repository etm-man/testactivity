package com.demo.flowable.service.impl;

import com.demo.flowable.common.constant.WfConstants;
import com.demo.flowable.common.context.UserContext;
import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.common.util.DateUtil;
import com.demo.flowable.entity.WfApproveRecord;
import com.demo.flowable.req.task.TaskCompleteReq;
import com.demo.flowable.req.task.TaskDelegateReq;
import com.demo.flowable.req.task.TaskQueryReq;
import com.demo.flowable.req.task.TaskRejectReq;
import com.demo.flowable.req.task.TaskSignReq;
import com.demo.flowable.req.task.TaskTransferReq;
import com.demo.flowable.res.task.TaskDetailRes;
import com.demo.flowable.res.task.TaskRes;
import com.demo.flowable.service.SysUserService;
import com.demo.flowable.service.WfApproveRecordService;
import com.demo.flowable.service.WfTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.SequenceFlow;
import org.flowable.bpmn.model.StartEvent;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.identitylink.api.IdentityLink;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 任务服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfTaskServiceImpl implements WfTaskService {

    private final TaskService taskService;
    private final RuntimeService runtimeService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;
    private final WfApproveRecordService approveRecordService;
    private final SysUserService userService;

    @Override
    public PageResult<TaskRes> pageTodo(TaskQueryReq req) {
        var query = taskService.createTaskQuery().taskCandidateOrAssigned(UserContext.getUserId());
        applyTaskFilters(query, req);
        long total = query.count();
        List<Task> list = query.orderByTaskCreateTime().desc()
                .listPage((req.getPageNum() - 1) * req.getPageSize(), req.getPageSize());
        Map<String, ProcessDefinition> pdMap = resolveProcessDefMap(
                list.stream().map(Task::getProcessDefinitionId).filter(Objects::nonNull).collect(Collectors.toSet()));
        List<TaskRes> resList = list.stream().map(t -> {
            TaskRes res = toTaskRes(t);
            fillProcessDef(res, pdMap);
            return res;
        }).toList();
        return PageResult.of(resList, total, req);
    }

    @Override
    public PageResult<TaskRes> pageDone(TaskQueryReq req) {
        var query = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(UserContext.getUserId())
                .finished();
        if (req.getName() != null && !req.getName().isBlank()) {
            query.taskNameLike("%" + req.getName() + "%");
        }
        if (req.getProcessInstanceId() != null && !req.getProcessInstanceId().isBlank()) {
            query.processInstanceId(req.getProcessInstanceId());
        }
        if (req.getProcessDefinitionKey() != null && !req.getProcessDefinitionKey().isBlank()) {
            query.processDefinitionKey(req.getProcessDefinitionKey());
        }
        long total = query.count();
        List<HistoricTaskInstance> list = query.orderByHistoricTaskInstanceEndTime().desc()
                .listPage((req.getPageNum() - 1) * req.getPageSize(), req.getPageSize());
        Map<String, ProcessDefinition> pdMap = resolveProcessDefMap(
                list.stream().map(HistoricTaskInstance::getProcessDefinitionId).filter(Objects::nonNull).collect(Collectors.toSet()));
        List<TaskRes> resList = list.stream().map(h -> {
            TaskRes res = toTaskRes(h);
            fillProcessDef(res, pdMap);
            return res;
        }).toList();
        return PageResult.of(resList, total, req);
    }

    @Override
    public TaskDetailRes detail(String taskId) {
        Task task = getTask(taskId);
        TaskDetailRes res = new TaskDetailRes();
        copyTaskFields(task, res);
        fillProcessDef(res, resolveProcessDefMap(List.of(task.getProcessDefinitionId())));

        res.setVariables(taskService.getVariables(taskId));
        List<IdentityLink> links = taskService.getIdentityLinksForTask(taskId);
        res.setCandidateUsers(links.stream()
                .filter(l -> "candidate".equals(l.getType()) && l.getUserId() != null)
                .map(IdentityLink::getUserId).toList());
        res.setCandidateGroups(links.stream()
                .filter(l -> "candidate".equals(l.getType()) && l.getGroupId() != null)
                .map(IdentityLink::getGroupId).toList());
        if (task.getAssignee() != null) {
            res.setAssigneeName(resolveName(task.getAssignee()));
        }
        res.setApproveRecords(approveRecordService.listByInstance(task.getProcessInstanceId())
                .stream().map(this::toApproveItem).toList());
        return res;
    }

    @Override
    public void claim(String taskId) {
        taskService.claim(taskId, UserContext.getUserId());
        log.info("认领任务: taskId={}, user={}", taskId, UserContext.getUserId());
    }

    @Override
    public void unclaim(String taskId) {
        taskService.unclaim(taskId);
        log.info("取消认领任务: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(TaskCompleteReq req) {
        Task task = getTask(req.getTaskId());
        String result = req.getResult() == null ? WfConstants.APPROVE : req.getResult();
        String opinion = req.getOpinion();

        if (opinion != null && !opinion.isBlank()) {
            taskService.addComment(task.getId(), task.getProcessInstanceId(), opinion);
        }

        if (WfConstants.REJECT.equals(result)) {
            rejectInternal(task, req.getTargetActivityId(), opinion);
        } else {
            Map<String, Object> vars = req.getVariables() == null ? new HashMap<>() : new HashMap<>(req.getVariables());
            if (req.getLocalVariables() != null && !req.getLocalVariables().isEmpty()) {
                taskService.complete(task.getId(), vars, req.getLocalVariables());
            } else {
                taskService.complete(task.getId(), vars);
            }
        }

        String assignee = task.getAssignee() != null ? task.getAssignee() : UserContext.getUserId();
        approveRecordService.record(task.getProcessInstanceId(), task.getId(), task.getName(),
                task.getTaskDefinitionKey(), assignee, resolveName(assignee), result, opinion);
        log.info("完成任务: taskId={}, result={}, assignee={}", task.getId(), result, assignee);
    }

    @Override
    public void transfer(TaskTransferReq req) {
        Task task = getTask(req.getTaskId());
        taskService.setAssignee(req.getTaskId(), req.getAssignee());
        if (req.getOpinion() != null && !req.getOpinion().isBlank()) {
            taskService.addComment(req.getTaskId(), task.getProcessInstanceId(), "转办：" + req.getOpinion());
        }
        log.info("转办任务: taskId={}, from={}, to={}", req.getTaskId(), task.getAssignee(), req.getAssignee());
    }

    @Override
    public void delegate(TaskDelegateReq req) {
        taskService.delegateTask(req.getTaskId(), req.getDelegateUser());
        log.info("委派任务: taskId={}, to={}", req.getTaskId(), req.getDelegateUser());
    }

    @Override
    public void resolve(String taskId) {
        taskService.resolveTask(taskId);
        log.info("解决委派任务: taskId={}", taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(TaskRejectReq req) {
        Task task = getTask(req.getTaskId());
        rejectInternal(task, req.getTargetActivityId(), req.getOpinion());
        approveRecordService.record(task.getProcessInstanceId(), task.getId(), task.getName(),
                task.getTaskDefinitionKey(), UserContext.getUserId(), resolveName(UserContext.getUserId()),
                WfConstants.REJECT, req.getOpinion());
        log.info("驳回任务: taskId={}", task.getId());
    }

    @Override
    public void addSign(TaskSignReq req) {
        getTask(req.getTaskId());
        for (String userId : req.getUserIds()) {
            taskService.addCandidateUser(req.getTaskId(), userId);
        }
        log.info("加签: taskId={}, users={}", req.getTaskId(), req.getUserIds());
    }

    @Override
    public void reduceSign(TaskSignReq req) {
        getTask(req.getTaskId());
        for (String userId : req.getUserIds()) {
            taskService.deleteCandidateUser(req.getTaskId(), userId);
        }
        log.info("减签: taskId={}, users={}", req.getTaskId(), req.getUserIds());
    }

    // ---------------- 内部方法 ----------------

    /**
     * 批量查询流程定义（id -> ProcessDefinition），避免逐条 N+1 查询。
     */
    private Map<String, ProcessDefinition> resolveProcessDefMap(Collection<String> processDefinitionIds) {
        if (processDefinitionIds == null || processDefinitionIds.isEmpty()) {
            return Map.of();
        }
        return repositoryService.createProcessDefinitionQuery()
                .processDefinitionIds(new HashSet<>(processDefinitionIds))
                .list().stream()
                .collect(Collectors.toMap(ProcessDefinition::getId, Function.identity()));
    }

    /**
     * 填充任务响应中的流程定义 key / 名称。
     */
    private void fillProcessDef(TaskRes res, Map<String, ProcessDefinition> pdMap) {
        ProcessDefinition pd = pdMap.get(res.getProcessDefinitionId());
        if (pd != null) {
            res.setProcessDefinitionKey(pd.getKey());
            res.setProcessDefinitionName(pd.getName());
        }
    }


    private void rejectInternal(Task task, String targetActivityId, String opinion) {
        String currentKey = task.getTaskDefinitionKey();
        String target = targetActivityId;
        if (target == null || target.isBlank()) {
            target = findPreviousUserTask(task.getProcessDefinitionId(), currentKey);
        }
        if (target == null || target.isBlank()) {
            throw new BusinessException("未找到可驳回的上一节点，请指定 targetActivityId");
        }
        Map<String, Object> vars = new HashMap<>();
        vars.put(WfConstants.VAR_APPROVE_RESULT, WfConstants.REJECT);
        vars.put(WfConstants.VAR_APPROVE_OPINION, opinion);
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(task.getProcessInstanceId())
                .moveActivityIdsToSingleActivityId(List.of(currentKey), target)
                .processVariables(vars)
                .changeState();
    }

    /**
     * 从 BPMN 模型中向上回溯，找到当前节点的上一个用户任务节点 key。
     */
    private String findPreviousUserTask(String processDefinitionId, String currentActivityKey) {
        var model = repositoryService.getBpmnModel(processDefinitionId);
        if (model == null) {
            return null;
        }
        Deque<String> stack = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        for (FlowElement fe : model.getMainProcess().getFlowElements()) {
            if (fe instanceof SequenceFlow sf && currentActivityKey.equals(sf.getTargetRef())) {
                stack.push(sf.getSourceRef());
            }
        }
        while (!stack.isEmpty()) {
            String id = stack.pop();
            if (!visited.add(id)) {
                continue;
            }
            FlowElement fe = model.getFlowElement(id);
            if (fe instanceof UserTask) {
                return id;
            }
            if (fe instanceof StartEvent || fe == null) {
                continue;
            }
            for (FlowElement e : model.getMainProcess().getFlowElements()) {
                if (e instanceof SequenceFlow sf && id.equals(sf.getTargetRef())) {
                    stack.push(sf.getSourceRef());
                }
            }
        }
        return null;
    }

    private Task getTask(String taskId) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "任务不存在或已完成");
        }
        return task;
    }

    private String resolveName(String userId) {
        if (userId == null) {
            return null;
        }
        return userService.getRealNameMap(List.of(userId)).get(userId);
    }

    private void applyTaskFilters(org.flowable.task.api.TaskQuery query, TaskQueryReq req) {
        if (req.getName() != null && !req.getName().isBlank()) {
            query.taskNameLike("%" + req.getName() + "%");
        }
        if (req.getProcessInstanceId() != null && !req.getProcessInstanceId().isBlank()) {
            query.processInstanceId(req.getProcessInstanceId());
        }
        if (req.getProcessDefinitionKey() != null && !req.getProcessDefinitionKey().isBlank()) {
            query.processDefinitionKey(req.getProcessDefinitionKey());
        }
        if (Boolean.TRUE.equals(req.getSuspended())) {
            query.suspended();
        } else if (Boolean.FALSE.equals(req.getSuspended())) {
            query.active();
        }
    }

    private void copyTaskFields(Task task, TaskRes res) {
        res.setId(task.getId());
        res.setName(task.getName());
        res.setAssignee(task.getAssignee());
        res.setOwner(task.getOwner());
        res.setProcessInstanceId(task.getProcessInstanceId());
        res.setProcessDefinitionId(task.getProcessDefinitionId());
        res.setTaskDefinitionKey(task.getTaskDefinitionKey());
        res.setPriority(task.getPriority());
        res.setSuspended(task.isSuspended());
        res.setCreateTime(DateUtil.toLocalDateTime(task.getCreateTime()));
        res.setDueDate(DateUtil.toLocalDateTime(task.getDueDate()));
    }

    private TaskRes toTaskRes(Task task) {
        TaskRes res = new TaskRes();
        copyTaskFields(task, res);
        return res;
    }

    private TaskRes toTaskRes(HistoricTaskInstance h) {
        TaskRes res = new TaskRes();
        res.setId(h.getId());
        res.setName(h.getName());
        res.setAssignee(h.getAssignee());
        res.setOwner(h.getOwner());
        res.setProcessInstanceId(h.getProcessInstanceId());
        res.setProcessDefinitionId(h.getProcessDefinitionId());
        res.setTaskDefinitionKey(h.getTaskDefinitionKey());
        res.setPriority(h.getPriority());
        res.setSuspended(false);
        res.setCreateTime(DateUtil.toLocalDateTime(h.getCreateTime()));
        res.setDueDate(DateUtil.toLocalDateTime(h.getDueDate()));
        return res;
    }

    private TaskDetailRes.ApproveRecordItem toApproveItem(WfApproveRecord r) {
        TaskDetailRes.ApproveRecordItem item = new TaskDetailRes.ApproveRecordItem();
        item.setAssignee(r.getAssignee());
        item.setAssigneeName(r.getAssigneeName());
        item.setResult(r.getResult());
        item.setOpinion(r.getOpinion());
        item.setCreateTime(r.getCreateTime());
        return item;
    }
}
