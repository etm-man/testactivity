package com.demo.flowable.res.auth;

import lombok.Data;

/**
 * 登录响应。
 */
@Data
public class LoginRes {

    private String token;
    private String userId;
    private String username;
    private String realName;
    private String roleCode;
}
