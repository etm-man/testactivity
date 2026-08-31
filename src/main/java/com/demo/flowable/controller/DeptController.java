package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageReq;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.dept.DeptSaveReq;
import com.demo.flowable.res.dept.DeptRes;
import com.demo.flowable.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 部门管理接口。
 */
@Tag(name = "03-部门管理")
@RestController
@RequestMapping("/api/depts")
@RequiredArgsConstructor
public class DeptController {

    private final SysDeptService deptService;

    @Operation(summary = "部门列表")
    @GetMapping
    public R<List<DeptRes>> list() {
        return R.ok(deptService.listAll());
    }

    @Operation(summary = "分页查询部门")
    @GetMapping("/page")
    public R<PageResult<DeptRes>> page(@ModelAttribute PageReq req) {
        return R.ok(deptService.pageDepts(req));
    }

    @Operation(summary = "新增部门")
    @PostMapping
    public R<Long> create(@Valid @RequestBody DeptSaveReq req) {
        return R.ok(deptService.createDept(req));
    }

    @Operation(summary = "编辑部门")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody DeptSaveReq req) {
        deptService.updateDept(id, req);
        return R.ok();
    }

    @Operation(summary = "删除部门")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        deptService.deleteDept(id);
        return R.ok();
    }
}
