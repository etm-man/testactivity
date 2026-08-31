package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.instance.InstanceQueryReq;
import com.demo.flowable.req.instance.StartInstanceReq;
import com.demo.flowable.res.instance.InstanceRes;
import com.demo.flowable.service.WfInstanceService;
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

/**
 * 流程实例管理接口。
 */
@Tag(name = "06-流程实例")
@RestController
@RequestMapping("/api/process-instances")
@RequiredArgsConstructor
public class InstanceController {

    private final WfInstanceService instanceService;

    @Operation(summary = "启动流程实例")
    @PostMapping
    public R<InstanceRes> start(@Valid @RequestBody StartInstanceReq req) {
        return R.ok(instanceService.start(req));
    }

    @Operation(summary = "分页查询运行中实例")
    @GetMapping
    public R<PageResult<InstanceRes>> page(@ModelAttribute InstanceQueryReq req) {
        return R.ok(instanceService.page(req));
    }

    @Operation(summary = "实例详情")
    @GetMapping("/{id}")
    public R<InstanceRes> detail(@PathVariable String id) {
        return R.ok(instanceService.detail(id));
    }

    @Operation(summary = "挂起实例")
    @PutMapping("/{id}/suspend")
    public R<Void> suspend(@PathVariable String id) {
        instanceService.suspend(id);
        return R.ok();
    }

    @Operation(summary = "激活实例")
    @PutMapping("/{id}/activate")
    public R<Void> activate(@PathVariable String id) {
        instanceService.activate(id);
        return R.ok();
    }

    @Operation(summary = "终止/删除实例（deleteHistory=true 时级联删除历史）")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable String id,
                          @RequestParam(required = false) String reason,
                          @RequestParam(defaultValue = "false") boolean deleteHistory) {
        if (deleteHistory) {
            instanceService.delete(id, reason);
        } else {
            instanceService.terminate(id, reason);
        }
        return R.ok();
    }

    @Operation(summary = "实例流程图（高亮当前节点）")
    @GetMapping(value = "/{id}/diagram", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> diagram(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(instanceService.getDiagram(id));
    }
}
