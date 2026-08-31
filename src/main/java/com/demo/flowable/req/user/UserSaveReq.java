package com.demo.flowable.req.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户新增/编辑请求。
 */
@Data
public class UserSaveReq {

    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 新增时必填，编辑时为空表示不修改 */
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String realName;

    private String email;

    private String phone;

    private Long deptId;

    /** employee / manager / hr */
    @NotBlank(message = "角色不能为空")
    private String roleCode;

    private Integer status;
}
