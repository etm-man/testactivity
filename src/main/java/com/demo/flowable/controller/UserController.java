package com.demo.flowable.controller;

import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.R;
import com.demo.flowable.req.user.ResetPasswordReq;
import com.demo.flowable.req.user.UserQueryReq;
import com.demo.flowable.req.user.UserSaveReq;
import com.demo.flowable.res.user.UserRes;
import com.demo.flowable.service.SysUserService;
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

/**
 * 用户管理接口。
 */
@Tag(name = "02-用户管理")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;

    @Operation(summary = "分页查询用户")
    @GetMapping
    public R<PageResult<UserRes>> page(@ModelAttribute UserQueryReq req) {
        return R.ok(userService.pageUsers(req));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    public R<UserRes> detail(@PathVariable Long id) {
        return R.ok(userService.getUser(id));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public R<Long> create(@Valid @RequestBody UserSaveReq req) {
        return R.ok(userService.createUser(req));
    }

    @Operation(summary = "编辑用户")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserSaveReq req) {
        userService.updateUser(id, req);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return R.ok();
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/password")
    public R<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordReq req) {
        userService.resetPassword(id, req.getPassword());
        return R.ok();
    }
}
