package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.process.DeployReq;
import com.demo.flowable.req.process.ProcessQueryReq;
import com.demo.flowable.res.process.FormFieldRes;
import com.demo.flowable.res.process.ProcessDefRes;
import com.demo.flowable.res.process.ProcessStepsRes;
import com.demo.flowable.service.WfProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 流程定义管理接口。
 */
@Tag(name = "05-流程定义")
@RestController
@RequestMapping("/api/process-definitions")
@RequiredArgsConstructor
public class ProcessDefController {

    private final WfProcessService processService;

    @Operation(summary = "分页查询流程定义")
    @GetMapping
    public R<PageResult<ProcessDefRes>> page(@ModelAttribute ProcessQueryReq req) {
        return R.ok(processService.page(req));
    }

    @Operation(summary = "部署流程（提交 BPMN XML）")
    @PostMapping("/deploy")
    public R<String> deploy(@Valid @RequestBody DeployReq req) {
        return R.ok(processService.deploy(req));
    }

    @Operation(summary = "流程定义详情")
    @GetMapping("/{id}")
    public R<ProcessDefRes> detail(@PathVariable String id) {
        return R.ok(processService.detail(id));
    }

    @Operation(summary = "流程步骤详情（节点审批配置/会签或签、连线条件）")
    @GetMapping("/{id}/steps")
    public R<ProcessStepsRes> steps(@PathVariable String id) {
        return R.ok(processService.getSteps(id));
    }

    @Operation(summary = "发起表单字段（startEvent 的 formProperty）")
    @GetMapping("/{id}/form")
    public R<List<FormFieldRes>> startForm(@PathVariable String id) {
        return R.ok(processService.getStartForm(id));
    }

    @Operation(summary = "挂起流程定义")
    @PutMapping("/{id}/suspend")
    public R<Void> suspend(@PathVariable String id) {
        processService.suspend(id);
        return R.ok();
    }

    @Operation(summary = "激活流程定义")
    @PutMapping("/{id}/activate")
    public R<Void> activate(@PathVariable String id) {
        processService.activate(id);
        return R.ok();
    }

    @Operation(summary = "删除部署（级联删除实例与历史）")
    @DeleteMapping("/deployments/{deploymentId}")
    public R<Void> delete(@PathVariable String deploymentId,
                          @RequestParam(defaultValue = "false") boolean cascade) {
        processService.deleteDeployment(deploymentId, cascade);
        return R.ok();
    }

    @Operation(summary = "流程定义 BPMN XML")
    @GetMapping(value = "/{id}/xml", produces = MediaType.TEXT_XML_VALUE)
    public ResponseEntity<String> xml(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.TEXT_XML).body(processService.getXml(id));
    }

    @Operation(summary = "流程图（PNG）")
    @GetMapping(value = "/{id}/diagram", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> diagram(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(processService.getDiagram(id));
    }
}
