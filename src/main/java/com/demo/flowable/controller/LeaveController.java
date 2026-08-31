package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.leave.LeaveQueryReq;
import com.demo.flowable.req.leave.LeaveSubmitReq;
import com.demo.flowable.res.leave.LeaveRes;
import com.demo.flowable.service.LeaveApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 请假示例业务接口。
 */
@Tag(name = "09-请假示例")
@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveApplyService leaveApplyService;

    @Operation(summary = "提交请假（启动流程）")
    @PostMapping
    public R<LeaveRes> submit(@Valid @RequestBody LeaveSubmitReq req) {
        return R.ok(leaveApplyService.submit(req));
    }

    @Operation(summary = "分页查询请假单")
    @GetMapping
    public R<PageResult<LeaveRes>> page(@ModelAttribute LeaveQueryReq req) {
        return R.ok(leaveApplyService.page(req));
    }

    @Operation(summary = "请假单详情")
    @GetMapping("/{id}")
    public R<LeaveRes> detail(@PathVariable Long id) {
        return R.ok(leaveApplyService.detail(id));
    }

    @Operation(summary = "撤销请假")
    @DeleteMapping("/{id}")
    public R<Void> cancel(@PathVariable Long id) {
        leaveApplyService.cancel(id);
        return R.ok();
    }
}
