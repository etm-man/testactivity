package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.history.HistoryQueryReq;
import com.demo.flowable.res.history.HistoricActivityRes;
import com.demo.flowable.res.history.HistoricInstanceRes;
import com.demo.flowable.res.history.HistoricTaskRes;
import com.demo.flowable.service.WfHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 历史数据接口。
 */
@Tag(name = "08-历史数据")
@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final WfHistoryService historyService;

    @Operation(summary = "历史流程实例")
    @GetMapping("/instances")
    public R<PageResult<HistoricInstanceRes>> instances(@ModelAttribute HistoryQueryReq req) {
        return R.ok(historyService.pageInstances(req));
    }

    @Operation(summary = "历史任务（含审批意见）")
    @GetMapping("/tasks")
    public R<PageResult<HistoricTaskRes>> tasks(@ModelAttribute HistoryQueryReq req) {
        return R.ok(historyService.pageTasks(req));
    }

    @Operation(summary = "流程轨迹")
    @GetMapping("/{processInstanceId}/activities")
    public R<List<HistoricActivityRes>> activities(@PathVariable String processInstanceId) {
        return R.ok(historyService.activities(processInstanceId));
    }

    @Operation(summary = "历史变量")
    @GetMapping("/{processInstanceId}/variables")
    public R<Map<String, Object>> variables(@PathVariable String processInstanceId) {
        return R.ok(historyService.variables(processInstanceId));
    }
}
