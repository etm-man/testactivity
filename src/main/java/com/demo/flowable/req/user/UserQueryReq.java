package com.demo.flowable.req.user;

import com.demo.flowable.common.result.PageReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户查询请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserQueryReq extends PageReq {

    /** 用户名（模糊） */
    private String username;

    /** 姓名（模糊） */
    private String realName;

    private Long deptId;

    private Integer status;
}
