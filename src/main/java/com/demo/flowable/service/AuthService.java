package com.demo.flowable.service;

import com.demo.flowable.req.auth.LoginReq;
import com.demo.flowable.res.auth.LoginRes;

/**
 * 认证服务。
 */
public interface AuthService {

    /**
     * 登录：校验用户名密码，签发 JWT。
     */
    LoginRes login(LoginReq req);
}
