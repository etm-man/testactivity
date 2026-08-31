package com.demo.flowable.service.impl;

import com.demo.flowable.entity.SysUser;
import com.demo.flowable.service.WfIdentityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.IdentityService;
import org.flowable.idm.api.Group;
import org.flowable.idm.api.User;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Flowable 身份管理服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfIdentityServiceImpl implements WfIdentityService {

    private final IdentityService identityService;

    @Override
    public void ensureGroup(String groupId, String name, String type) {
        long count = identityService.createGroupQuery().groupId(groupId).count();
        if (count == 0) {
            Group group = identityService.newGroup(groupId);
            group.setName(name);
            group.setType(type);
            identityService.saveGroup(group);
            log.info("创建流程用户组: id={}, name={}", groupId, name);
        }
    }

    @Override
    public void syncUser(SysUser user) {
        User fUser = identityService.createUserQuery().userId(user.getUsername()).singleResult();
        if (fUser == null) {
            fUser = identityService.newUser(user.getUsername());
        }
        fUser.setFirstName(user.getRealName());
        fUser.setLastName("");
        fUser.setEmail(user.getEmail());
        identityService.saveUser(fUser);

        // 维护单一角色成员关系
        List<Group> existing = identityService.createGroupQuery().groupMember(user.getUsername()).list();
        for (Group g : existing) {
            identityService.deleteMembership(user.getUsername(), g.getId());
        }
        if (user.getRoleCode() != null && !user.getRoleCode().isBlank()) {
            ensureGroup(user.getRoleCode(), user.getRoleCode(), "role");
            identityService.createMembership(user.getUsername(), user.getRoleCode());
        }
    }

    @Override
    public void deleteUser(String userId) {
        List<Group> groups = identityService.createGroupQuery().groupMember(userId).list();
        for (Group g : groups) {
            identityService.deleteMembership(userId, g.getId());
        }
        identityService.deleteUser(userId);
    }

    @Override
    public List<Group> listGroups() {
        return identityService.createGroupQuery().orderByGroupId().asc().list();
    }

    @Override
    public void createGroup(String id, String name, String type) {
        ensureGroup(id, name, type);
    }

    @Override
    public void deleteGroup(String id) {
        identityService.deleteGroup(id);
    }

    @Override
    public List<User> listGroupMembers(String groupId) {
        return identityService.createUserQuery().memberOfGroup(groupId).list();
    }

    @Override
    public List<Group> listUserGroups(String userId) {
        return identityService.createGroupQuery().groupMember(userId).list();
    }
}
