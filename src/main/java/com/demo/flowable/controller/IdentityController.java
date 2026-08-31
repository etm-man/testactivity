package com.demo.flowable.controller;

import com.demo.flowable.common.result.R;
import com.demo.flowable.res.identity.GroupMemberRes;
import com.demo.flowable.res.identity.GroupRes;
import com.demo.flowable.service.WfIdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.flowable.idm.api.Group;
import org.flowable.idm.api.User;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 用户组（角色）管理接口。
 */
@Tag(name = "04-用户组管理")
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class IdentityController {

    private final WfIdentityService wfIdentityService;

    @Operation(summary = "用户组列表")
    @GetMapping
    public R<List<GroupRes>> list() {
        return R.ok(wfIdentityService.listGroups().stream().map(this::toGroupRes).toList());
    }

    @Operation(summary = "创建用户组")
    @PostMapping
    public R<Void> create(@RequestBody Map<String, String> body) {
        wfIdentityService.createGroup(body.get("id"), body.get("name"), body.getOrDefault("type", "role"));
        return R.ok();
    }

    @Operation(summary = "删除用户组")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable String id) {
        wfIdentityService.deleteGroup(id);
        return R.ok();
    }

    @Operation(summary = "组内成员")
    @GetMapping("/{id}/members")
    public R<List<GroupMemberRes>> members(@PathVariable String id) {
        return R.ok(wfIdentityService.listGroupMembers(id).stream().map(this::toMemberRes).toList());
    }

    private GroupRes toGroupRes(Group g) {
        GroupRes res = new GroupRes();
        res.setId(g.getId());
        res.setName(g.getName());
        res.setType(g.getType());
        return res;
    }

    private GroupMemberRes toMemberRes(User u) {
        GroupMemberRes res = new GroupMemberRes();
        res.setUserId(u.getId());
        res.setName(u.getFirstName());
        res.setEmail(u.getEmail());
        return res;
    }
}
