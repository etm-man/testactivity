package com.demo.flowable.service.impl;

import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.common.util.JwtUtil;
import com.demo.flowable.common.util.PasswordUtil;
import com.demo.flowable.entity.SysUser;
import com.demo.flowable.req.auth.LoginReq;
import com.demo.flowable.res.auth.LoginRes;
import com.demo.flowable.service.AuthService;
import com.demo.flowable.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserService userService;
    private final JwtUtil jwtUtil;

    @Override
    public LoginRes login(LoginReq req) {
        SysUser user = userService.getByUsername(req.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        if (!PasswordUtil.verify(req.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        String token = jwtUtil.generate(user.getUsername(), user.getRealName());
        log.info("用户登录: username={}", user.getUsername());

        LoginRes res = new LoginRes();
        res.setToken(token);
        res.setUserId(user.getUsername());
        res.setUsername(user.getUsername());
        res.setRealName(user.getRealName());
        res.setRoleCode(user.getRoleCode());
        return res;
    }
}
