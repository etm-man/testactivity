package com.demo.flowable.controller;

import com.demo.flowable.common.context.UserContext;
import com.demo.flowable.common.result.R;
import com.demo.flowable.entity.SysUser;
import com.demo.flowable.req.auth.LoginReq;
import com.demo.flowable.res.auth.LoginRes;
import com.demo.flowable.res.user.UserRes;
import com.demo.flowable.service.AuthService;
import com.demo.flowable.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 */
@Tag(name = "01-认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SysUserService userService;

    @Operation(summary = "登录，返回 JWT")
    @PostMapping("/login")
    public R<LoginRes> login(@Valid @RequestBody LoginReq req) {
        return R.ok(authService.login(req));
    }

    @Operation(summary = "当前登录用户信息")
    @GetMapping("/me")
    public R<UserRes> me() {
        SysUser user = userService.getByUsername(UserContext.getUserId());
        return R.ok(userService.getUser(user.getId()));
    }
}
