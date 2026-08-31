package com.demo.flowable.res.identity;

import lombok.Data;

/**
 * 组成员响应。
 */
@Data
public class GroupMemberRes {

    private String userId;
    private String name;
    private String email;
}
