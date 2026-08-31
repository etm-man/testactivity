package com.demo.flowable.service.impl;

import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.req.process.DeployReq;
import com.demo.flowable.req.process.ProcessQueryReq;
import com.demo.flowable.res.process.FormFieldRes;
import com.demo.flowable.res.process.ProcessDefRes;
import com.demo.flowable.res.process.ProcessFlowRes;
import com.demo.flowable.res.process.ProcessNodeRes;
import com.demo.flowable.res.process.ProcessStepsRes;
import com.demo.flowable.service.WfProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.EndEvent;
import org.flowable.bpmn.model.ExclusiveGateway;
import org.flowable.bpmn.model.ExtensionElement;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.Gateway;
import org.flowable.bpmn.model.InclusiveGateway;
import org.flowable.bpmn.model.MultiInstanceLoopCharacteristics;
import org.flowable.bpmn.model.ParallelGateway;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.SequenceFlow;
import org.flowable.bpmn.model.StartEvent;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 流程定义服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfProcessServiceImpl implements WfProcessService {

    private final RepositoryService repositoryService;
    private final ProcessEngine processEngine;

    @Override
    public PageResult<ProcessDefRes> page(ProcessQueryReq req) {
        var query = repositoryService.createProcessDefinitionQuery();
        if (req.getKey() != null && !req.getKey().isBlank()) {
            query.processDefinitionKey(req.getKey());
        }
        if (req.getName() != null && !req.getName().isBlank()) {
            query.processDefinitionNameLike("%" + req.getName() + "%");
        }
        if (Boolean.TRUE.equals(req.getLatest())) {
            query.latestVersion();
        }
        if (Boolean.TRUE.equals(req.getSuspended())) {
            query.suspended();
        } else if (Boolean.FALSE.equals(req.getSuspended())) {
            query.active();
        }
        long total = query.count();
        List<ProcessDefinition> list = query
                .orderByProcessDefinitionKey().asc()
                .orderByProcessDefinitionVersion().desc()
                .listPage((req.getPageNum() - 1) * req.getPageSize(), req.getPageSize());
        return PageResult.of(list.stream().map(this::toRes).toList(), total, req);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deploy(DeployReq req) {
        String resourceName = (req.getKey() == null || req.getKey().isBlank() ? "process" : req.getKey())
                + ".bpmn20.xml";
        var deployment = repositoryService.createDeployment()
                .name(req.getName())
                .category(req.getCategory())
                .addString(resourceName, req.getXml())
                .deploy();
        log.info("部署流程: deploymentId={}, name={}", deployment.getId(), deployment.getName());
        return deployment.getId();
    }

    @Override
    public ProcessDefRes detail(String processDefinitionId) {
        ProcessDefinition pd = getProcessDefinition(processDefinitionId);
        return toRes(pd);
    }

    @Override
    public ProcessStepsRes getSteps(String processDefinitionId) {
        BpmnModel model = repositoryService.getBpmnModel(processDefinitionId);
        if (model == null || model.getMainProcess() == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "流程模型不存在");
        }
        Process process = model.getMainProcess();
        List<ProcessNodeRes> nodes = new ArrayList<>();
        List<ProcessFlowRes> flows = new ArrayList<>();
        for (FlowElement fe : process.getFlowElements()) {
            if (fe instanceof UserTask ut) {
                nodes.add(toUserTaskNode(ut));
            } else if (fe instanceof StartEvent) {
                nodes.add(toEventNode(fe, "startEvent", "开始"));
            } else if (fe instanceof EndEvent) {
                nodes.add(toEventNode(fe, "endEvent", "结束"));
            } else if (fe instanceof Gateway gw) {
                nodes.add(toGatewayNode(gw));
            } else if (fe instanceof SequenceFlow sf) {
                ProcessFlowRes flow = new ProcessFlowRes();
                flow.setId(sf.getId());
                flow.setSourceRef(sf.getSourceRef());
                flow.setTargetRef(sf.getTargetRef());
                flow.setCondition(sf.getConditionExpression());
                flows.add(flow);
            }
        }
        ProcessStepsRes res = new ProcessStepsRes();
        res.setNodes(nodes);
        res.setFlows(flows);
        return res;
    }

    @Override
    public List<FormFieldRes> getStartForm(String processDefinitionId) {
        BpmnModel model = repositoryService.getBpmnModel(processDefinitionId);
        if (model == null || model.getMainProcess() == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "流程模型不存在");
        }
        List<FormFieldRes> fields = new ArrayList<>();
        for (FlowElement fe : model.getMainProcess().getFlowElements()) {
            if (fe instanceof StartEvent start && start.getExtensionElements() != null) {
                for (List<ExtensionElement> list : start.getExtensionElements().values()) {
                    for (ExtensionElement ee : list) {
                        // 发起表单字段：自定义命名空间扩展 app:formField（Flowable 8 不再解析 flowable:formProperty）
                        if ("formField".equals(ee.getName())) {
                            FormFieldRes field = new FormFieldRes();
                            field.setId(attr(ee, "id"));
                            field.setName(attr(ee, "name"));
                            field.setType(attr(ee, "type"));
                            field.setRequired(Boolean.parseBoolean(attr(ee, "required")));
                            fields.add(field);
                        }
                    }
                }
                break;
            }
        }
        return fields;
    }

    private ProcessNodeRes toUserTaskNode(UserTask ut) {
        ProcessNodeRes node = new ProcessNodeRes();
        node.setId(ut.getId());
        node.setName(ut.getName());
        node.setType("userTask");
        node.setFormKey(ut.getFormKey());
        if (ut.getAssignee() != null && !ut.getAssignee().isBlank()) {
            node.setApproverType("assignee");
            node.setApprover(ut.getAssignee());
        } else if (ut.getCandidateUsers() != null && !ut.getCandidateUsers().isEmpty()) {
            node.setApproverType("candidateUsers");
            node.setApprover(String.join(",", ut.getCandidateUsers()));
        } else if (ut.getCandidateGroups() != null && !ut.getCandidateGroups().isEmpty()) {
            node.setApproverType("candidateGroups");
            node.setApprover(String.join(",", ut.getCandidateGroups()));
        } else {
            node.setApproverType("none");
        }
        MultiInstanceLoopCharacteristics mi = ut.getLoopCharacteristics();
        if (mi != null) {
            if (mi.isSequential()) {
                node.setSignType("sequential");
            } else if (mi.getCompletionCondition() != null
                    && mi.getCompletionCondition().contains("nrOfCompletedInstances")) {
                node.setSignType("orsign");
            } else {
                node.setSignType("countersign");
            }
            // 集合变量名（会签发起时前端需注入用户列表）。Flowable 8 存于 inputDataItem
            if (mi.getInputDataItem() != null) {
                node.setCollectionVar(mi.getInputDataItem().replace("${", "").replace("}", "").trim());
            }
            // 会签用户列表（自定义 app:signUsers 属性，逗号分隔）
            String signUsers = readNodeAttr(ut, "signUsers", "value");
            if (signUsers != null && !signUsers.isBlank()) {
                node.setApproverType("candidateUsers");
                node.setApprover(signUsers);
            }
        } else if ("candidateUsers".equals(node.getApproverType()) || "candidateGroups".equals(node.getApproverType())) {
            node.setSignType("orsign");
        } else {
            node.setSignType("single");
        }
        return node;
    }

    /**
     * 读取节点扩展元素属性（如 {@code <app:signUsers value="u1,u2"/>}）。
     */
    private String readNodeAttr(UserTask ut, String elementName, String attrName) {
        if (ut.getExtensionElements() == null) {
            return null;
        }
        for (List<ExtensionElement> list : ut.getExtensionElements().values()) {
            for (ExtensionElement ee : list) {
                if (elementName.equals(ee.getName())) {
                    String v = ee.getAttributeValue(null, attrName);
                    if (v == null) {
                        v = ee.getAttributeValue("http://demo.flowable/form", attrName);
                    }
                    return v;
                }
            }
        }
        return null;
    }

    private ProcessNodeRes toEventNode(FlowElement fe, String type, String defaultName) {
        ProcessNodeRes node = new ProcessNodeRes();
        node.setId(fe.getId());
        node.setName(fe.getName() != null ? fe.getName() : defaultName);
        node.setType(type);
        return node;
    }

    private ProcessNodeRes toGatewayNode(Gateway gw) {
        ProcessNodeRes node = new ProcessNodeRes();
        node.setId(gw.getId());
        node.setName(gw.getName());
        node.setType("gateway");
        if (gw instanceof ExclusiveGateway) {
            node.setSignType("exclusive");
        } else if (gw instanceof ParallelGateway) {
            node.setSignType("parallel");
        } else if (gw instanceof InclusiveGateway) {
            node.setSignType("inclusive");
        }
        return node;
    }

    private String attr(ExtensionElement ee, String name) {
        String v = ee.getAttributeValue(null, name);
        if (v == null) {
            v = ee.getAttributeValue("http://flowable.org/bpmn", name);
        }
        return v;
    }

    @Override
    public void suspend(String processDefinitionId) {
        repositoryService.suspendProcessDefinitionById(processDefinitionId);
        log.info("挂起流程定义: {}", processDefinitionId);
    }

    @Override
    public void activate(String processDefinitionId) {
        repositoryService.activateProcessDefinitionById(processDefinitionId);
        log.info("激活流程定义: {}", processDefinitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDeployment(String deploymentId, boolean cascade) {
        repositoryService.deleteDeployment(deploymentId, cascade);
        log.info("删除部署: deploymentId={}, cascade={}", deploymentId, cascade);
    }

    @Override
    public String getXml(String processDefinitionId) {
        ProcessDefinition pd = getProcessDefinition(processDefinitionId);
        try (InputStream is = repositoryService.getResourceAsStream(pd.getDeploymentId(), pd.getResourceName())) {
            if (is == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "流程资源不存在");
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BusinessException("读取流程 XML 失败");
        }
    }

    @Override
    public byte[] getDiagram(String processDefinitionId) {
        getProcessDefinition(processDefinitionId);
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
        try (InputStream is = processEngine.getProcessEngineConfiguration().getProcessDiagramGenerator()
                .generateDiagram(bpmnModel, "png", List.of(), true)) {
            if (is == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "流程图不存在");
            }
            return is.readAllBytes();
        } catch (IOException e) {
            throw new BusinessException("生成流程图失败");
        }
    }

    private ProcessDefinition getProcessDefinition(String processDefinitionId) {
        ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId).singleResult();
        if (pd == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "流程定义不存在");
        }
        return pd;
    }

    private ProcessDefRes toRes(ProcessDefinition pd) {
        ProcessDefRes res = new ProcessDefRes();
        res.setId(pd.getId());
        res.setKey(pd.getKey());
        res.setName(pd.getName());
        res.setVersion(pd.getVersion());
        res.setDeploymentId(pd.getDeploymentId());
        res.setCategory(pd.getCategory());
        res.setDescription(pd.getDescription());
        res.setSuspended(pd.isSuspended());
        res.setResourceName(pd.getResourceName());
        res.setDiagramResourceName(pd.getDiagramResourceName());
        return res;
    }
}
