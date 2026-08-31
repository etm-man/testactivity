package com.demo.flowable.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.entity.SysUser;
import com.demo.flowable.req.user.UserQueryReq;
import com.demo.flowable.req.user.UserSaveReq;
import com.demo.flowable.res.user.UserRes;

import java.util.Collection;
import java.util.Map;

/**
 * 系统用户服务。
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 分页查询用户。
     */
    PageResult<UserRes> pageUsers(UserQueryReq req);

    /**
     * 查询用户详情。
     */
    UserRes getUser(Long id);

    /**
     * 根据用户名查询用户（用于登录鉴权）。
     */
    SysUser getByUsername(String username);

    /**
     * 批量获取姓名映射（username -> realName）。
     */
    Map<String, String> getRealNameMap(Collection<String> usernames);

    /**
     * 新增用户（含 Flowable 身份同步）。
     */
    Long createUser(UserSaveReq req);

    /**
     * 编辑用户（密码为空则不修改）。
     */
    void updateUser(Long id, UserSaveReq req);

    /**
     * 删除用户（逻辑删除 + Flowable 身份清理）。
     */
    void deleteUser(Long id);

    /**
     * 重置密码。
     */
    void resetPassword(Long id, String newPassword);
}
