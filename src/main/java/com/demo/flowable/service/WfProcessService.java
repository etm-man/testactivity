package com.demo.flowable.service;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.req.process.DeployReq;
import com.demo.flowable.req.process.ProcessQueryReq;
import com.demo.flowable.res.process.FormFieldRes;
import com.demo.flowable.res.process.ProcessDefRes;
import com.demo.flowable.res.process.ProcessStepsRes;

import java.util.List;

/**
 * 流程定义服务。
 */
public interface WfProcessService {

    /**
     * 分页查询流程定义。
     */
    PageResult<ProcessDefRes> page(ProcessQueryReq req);

    /**
     * 部署流程（BPMN XML 文本）。
     *
     * @return 部署 ID
     */
    String deploy(DeployReq req);

    /**
     * 流程定义详情。
     */
    ProcessDefRes detail(String processDefinitionId);

    /**
     * 流程步骤详情（解析 BPMN：节点审批配置/会签或签、连线条件）。
     */
    ProcessStepsRes getSteps(String processDefinitionId);

    /**
     * 发起表单字段（由流程 startEvent 的 flowable:formProperty 定义）。
     */
    List<FormFieldRes> getStartForm(String processDefinitionId);

    /**
     * 挂起流程定义（挂起后不可再启动新实例）。
     */
    void suspend(String processDefinitionId);

    /**
     * 激活流程定义。
     */
    void activate(String processDefinitionId);

    /**
     * 删除部署（cascade=true 时级联删除流程实例与历史）。
     */
    void deleteDeployment(String deploymentId, boolean cascade);

    /**
     * 获取流程定义 BPMN XML。
     */
    String getXml(String processDefinitionId);

    /**
     * 生成流程图（PNG）。
     */
    byte[] getDiagram(String processDefinitionId);
}
