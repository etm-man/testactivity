package com.demo.flowable.service;

import com.demo.flowable.entity.SysUser;
import org.flowable.idm.api.Group;
import org.flowable.idm.api.User;

import java.util.List;

/**
 * Flowable 身份管理服务（封装流程引擎 IdentityService，管理 ACT_ID_* 表）。
 */
public interface WfIdentityService {

    /**
     * 确保用户组存在（不存在则创建）。
     *
     * @param groupId 组 ID
     * @param name    组名称
     * @param type    组类型
     */
    void ensureGroup(String groupId, String name, String type);

    /**
     * 将业务用户同步到 Flowable 身份表，并维护其与角色的成员关系。
     *
     * @param user 业务用户
     */
    void syncUser(SysUser user);

    /**
     * 从 Flowable 身份表删除用户及其成员关系。
     *
     * @param userId 用户 ID（username）
     */
    void deleteUser(String userId);

    /**
     * 查询所有用户组。
     */
    List<Group> listGroups();

    /**
     * 创建用户组。
     */
    void createGroup(String id, String name, String type);

    /**
     * 删除用户组。
     */
    void deleteGroup(String id);

    /**
     * 查询组内成员。
     */
    List<User> listGroupMembers(String groupId);

    /**
     * 查询用户所属组。
     */
    List<Group> listUserGroups(String userId);
}
