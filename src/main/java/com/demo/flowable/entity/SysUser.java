package com.demo.flowable.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.demo.flowable.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户。username 同时作为 Flowable 身份用户 ID。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /** 用户名（唯一，Flowable 用户 ID） */
    private String username;

    /** 密码（PBKDF2 哈希） */
    private String password;

    /** 姓名 */
    private String realName;

    private String email;

    private String phone;

    /** 部门 ID */
    private Long deptId;

    /** 角色编码（映射 Flowable 用户组：employee/manager/hr） */
    private String roleCode;

    /** 状态：1 正常，0 禁用 */
    private Integer status;
}
