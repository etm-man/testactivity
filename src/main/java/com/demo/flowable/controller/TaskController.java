package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.task.TaskCompleteReq;
import com.demo.flowable.req.task.TaskDelegateReq;
import com.demo.flowable.req.task.TaskQueryReq;
import com.demo.flowable.req.task.TaskRejectReq;
import com.demo.flowable.req.task.TaskSignReq;
import com.demo.flowable.req.task.TaskTransferReq;
import com.demo.flowable.res.task.TaskDetailRes;
import com.demo.flowable.res.task.TaskRes;
import com.demo.flowable.service.WfTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 任务管理接口。
 */
@Tag(name = "07-任务管理")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final WfTaskService taskService;

    @Operation(summary = "我的待办")
    @GetMapping("/todo")
    public R<PageResult<TaskRes>> todo(@ModelAttribute TaskQueryReq req) {
        return R.ok(taskService.pageTodo(req));
    }

    @Operation(summary = "我的已办")
    @GetMapping("/done")
    public R<PageResult<TaskRes>> done(@ModelAttribute TaskQueryReq req) {
        return R.ok(taskService.pageDone(req));
    }

    @Operation(summary = "任务详情")
    @GetMapping("/{id}")
    public R<TaskDetailRes> detail(@PathVariable String id) {
        return R.ok(taskService.detail(id));
    }

    @Operation(summary = "认领任务")
    @PostMapping("/{id}/claim")
    public R<Void> claim(@PathVariable String id) {
        taskService.claim(id);
        return R.ok();
    }

    @Operation(summary = "取消认领")
    @PostMapping("/{id}/unclaim")
    public R<Void> unclaim(@PathVariable String id) {
        taskService.unclaim(id);
        return R.ok();
    }

    @Operation(summary = "完成任务（审批，result=reject 触发驳回）")
    @PostMapping("/complete")
    public R<Void> complete(@Valid @RequestBody TaskCompleteReq req) {
        taskService.complete(req);
        return R.ok();
    }

    @Operation(summary = "转办")
    @PostMapping("/transfer")
    public R<Void> transfer(@Valid @RequestBody TaskTransferReq req) {
        taskService.transfer(req);
        return R.ok();
    }

    @Operation(summary = "委派")
    @PostMapping("/delegate")
    public R<Void> delegate(@Valid @RequestBody TaskDelegateReq req) {
        taskService.delegate(req);
        return R.ok();
    }

    @Operation(summary = "解决委派")
    @PostMapping("/{id}/resolve")
    public R<Void> resolve(@PathVariable String id) {
        taskService.resolve(id);
        return R.ok();
    }

    @Operation(summary = "驳回")
    @PostMapping("/reject")
    public R<Void> reject(@Valid @RequestBody TaskRejectReq req) {
        taskService.reject(req);
        return R.ok();
    }

    @Operation(summary = "加签")
    @PostMapping("/add-sign")
    public R<Void> addSign(@Valid @RequestBody TaskSignReq req) {
        taskService.addSign(req);
        return R.ok();
    }

    @Operation(summary = "减签")
    @PostMapping("/reduce-sign")
    public R<Void> reduceSign(@Valid @RequestBody TaskSignReq req) {
        taskService.reduceSign(req);
        return R.ok();
    }
}
