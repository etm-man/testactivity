package com.demo.flowable.service.impl;

import com.demo.flowable.common.constant.WfConstants;
import com.demo.flowable.common.context.UserContext;
import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.common.util.DateUtil;
import com.demo.flowable.req.instance.InstanceQueryReq;
import com.demo.flowable.req.instance.StartInstanceReq;
import com.demo.flowable.res.instance.InstanceRes;
import com.demo.flowable.service.WfInstanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.HistoryService;
import org.flowable.engine.IdentityService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程实例服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfInstanceServiceImpl implements WfInstanceService {

    private final RuntimeService runtimeService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;
    private final IdentityService identityService;
    private final ProcessEngine processEngine;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InstanceRes start(StartInstanceReq req) {
        if (req.getProcessDefinitionKey() == null && req.getProcessDefinitionId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "processDefinitionKey 与 processDefinitionId 至少提供一个");
        }
        String initiator = req.getInitiator() != null ? req.getInitiator() : UserContext.getUserId();
        Map<String, Object> vars = new HashMap<>();
        if (req.getVariables() != null) {
            vars.putAll(req.getVariables());
        }
        vars.put(WfConstants.VAR_INITIATOR, initiator);

        // 设置认证用户，使 ${initiator} 表达式与 startedBy 生效
        identityService.setAuthenticatedUserId(initiator);
        ProcessInstance pi;
        try {
            var builder = runtimeService.createProcessInstanceBuilder();
            if (req.getProcessDefinitionKey() != null) {
                builder.processDefinitionKey(req.getProcessDefinitionKey());
            } else {
                builder.processDefinitionId(req.getProcessDefinitionId());
            }
            builder.businessKey(req.getBusinessKey());
            builder.variables(vars);
            pi = builder.start();
        } finally {
            identityService.setAuthenticatedUserId(null);
        }
        log.info("启动流程实例: id={}, key={}, initiator={}",
                pi.getId(), pi.getProcessDefinitionKey(), initiator);
        return toRes(pi);
    }

    @Override
    public PageResult<InstanceRes> page(InstanceQueryReq req) {
        var query = runtimeService.createProcessInstanceQuery();
        if (req.getProcessInstanceId() != null && !req.getProcessInstanceId().isBlank()) {
            query.processInstanceId(req.getProcessInstanceId());
        }
        if (req.getProcessDefinitionKey() != null && !req.getProcessDefinitionKey().isBlank()) {
            query.processDefinitionKey(req.getProcessDefinitionKey());
        }
        if (req.getBusinessKey() != null && !req.getBusinessKey().isBlank()) {
            query.processInstanceBusinessKey(req.getBusinessKey());
        }
        if (req.getStartedBy() != null && !req.getStartedBy().isBlank()) {
            query.startedBy(req.getStartedBy());
        }
        if (Boolean.TRUE.equals(req.getSuspended())) {
            query.suspended();
        } else if (Boolean.FALSE.equals(req.getSuspended())) {
            query.active();
        }
        long total = query.count();
        List<ProcessInstance> list = query.orderByProcessInstanceId().desc()
                .listPage((req.getPageNum() - 1) * req.getPageSize(), req.getPageSize());
        return PageResult.of(list.stream().map(this::toRes).toList(), total, req);
    }

    @Override
    public InstanceRes detail(String processInstanceId) {
        ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId).singleResult();
        if (pi == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "流程实例不存在或已结束");
        }
        return toRes(pi);
    }

    @Override
    public void suspend(String processInstanceId) {
        runtimeService.suspendProcessInstanceById(processInstanceId);
    }

    @Override
    public void activate(String processInstanceId) {
        runtimeService.activateProcessInstanceById(processInstanceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void terminate(String processInstanceId, String reason) {
        runtimeService.deleteProcessInstance(processInstanceId, reason);
        log.info("终止流程实例: id={}, reason={}", processInstanceId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String processInstanceId, String reason) {
        runtimeService.deleteProcessInstance(processInstanceId, reason);
        historyService.deleteHistoricProcessInstance(processInstanceId);
        log.info("删除流程实例: id={}, reason={}", processInstanceId, reason);
    }

    @Override
    public byte[] getDiagram(String processInstanceId) {
        ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId).singleResult();
        if (pi == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "流程实例不存在或已结束");
        }
        BpmnModel bpmnModel = repositoryService.getBpmnModel(pi.getProcessDefinitionId());
        List<String> activeIds = runtimeService.getActiveActivityIds(processInstanceId);
        try (InputStream is = processEngine.getProcessEngineConfiguration().getProcessDiagramGenerator()
                .generateDiagram(bpmnModel, "png", activeIds, true)) {
            return is.readAllBytes();
        } catch (IOException e) {
            throw new BusinessException("生成流程图失败");
        }
    }

    private InstanceRes toRes(ProcessInstance pi) {
        InstanceRes res = new InstanceRes();
        res.setId(pi.getId());
        res.setProcessDefinitionId(pi.getProcessDefinitionId());
        res.setProcessDefinitionKey(pi.getProcessDefinitionKey());
        res.setProcessDefinitionName(pi.getProcessDefinitionName());
        res.setName(pi.getName());
        res.setBusinessKey(pi.getBusinessKey());
        res.setStartedBy(pi.getStartUserId());
        res.setSuspended(pi.isSuspended());
        res.setEnded(pi.isEnded());
        res.setStartTime(DateUtil.toLocalDateTime(pi.getStartTime()));
        res.setActiveActivityIds(runtimeService.getActiveActivityIds(pi.getId()));
        return res;
    }
}
