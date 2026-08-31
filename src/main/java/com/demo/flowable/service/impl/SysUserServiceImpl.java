package com.demo.flowable.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.common.util.PasswordUtil;
import com.demo.flowable.entity.SysUser;
import com.demo.flowable.mapper.SysUserMapper;
import com.demo.flowable.req.user.UserQueryReq;
import com.demo.flowable.req.user.UserSaveReq;
import com.demo.flowable.res.user.UserRes;
import com.demo.flowable.service.SysDeptService;
import com.demo.flowable.service.SysUserService;
import com.demo.flowable.service.WfIdentityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统用户服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysDeptService deptService;
    private final WfIdentityService wfIdentityService;

    @Override
    public PageResult<UserRes> pageUsers(UserQueryReq req) {
        IPage<SysUser> page = lambdaQuery()
                .like(StringUtils.hasText(req.getUsername()), SysUser::getUsername, req.getUsername())
                .like(StringUtils.hasText(req.getRealName()), SysUser::getRealName, req.getRealName())
                .eq(req.getDeptId() != null, SysUser::getDeptId, req.getDeptId())
                .eq(req.getStatus() != null, SysUser::getStatus, req.getStatus())
                .orderByDesc(SysUser::getId)
                .page(new Page<>(req.getPageNum(), req.getPageSize()));

        List<SysUser> records = page.getRecords();
        Map<Long, String> deptMap = deptService.getDeptNameMap(
                records.stream().map(SysUser::getDeptId).filter(Objects::nonNull).collect(Collectors.toList()));
        List<UserRes> list = records.stream().map(u -> toRes(u, deptMap)).toList();
        return PageResult.of(list, page.getTotal(), req);
    }

    @Override
    public UserRes getUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        Map<Long, String> deptMap = deptService.getDeptNameMap(
                user.getDeptId() == null ? List.of() : List.of(user.getDeptId()));
        return toRes(user, deptMap);
    }

    @Override
    public SysUser getByUsername(String username) {
        return lambdaQuery().eq(SysUser::getUsername, username).one();
    }

    @Override
    public Map<String, String> getRealNameMap(Collection<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Map.of();
        }
        return lambdaQuery().in(SysUser::getUsername, usernames).list().stream()
                .collect(Collectors.toMap(SysUser::getUsername, SysUser::getRealName, (a, b) -> a));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserSaveReq req) {
        long exists = lambdaQuery().eq(SysUser::getUsername, req.getUsername()).count();
        if (exists > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(req, user);
        user.setPassword(PasswordUtil.hash(req.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        save(user);
        wfIdentityService.syncUser(user);
        log.info("新增用户: id={}, username={}", user.getId(), user.getUsername());
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserSaveReq req) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setRealName(req.getRealName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setDeptId(req.getDeptId());
        user.setRoleCode(req.getRoleCode());
        if (req.getStatus() != null) {
            user.setStatus(req.getStatus());
        }
        if (StringUtils.hasText(req.getPassword())) {
            user.setPassword(PasswordUtil.hash(req.getPassword()));
        }
        updateById(user);
        wfIdentityService.syncUser(user);
        log.info("编辑用户: id={}, username={}", id, user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        removeById(id);
        wfIdentityService.deleteUser(user.getUsername());
        log.info("删除用户: id={}, username={}", id, user.getUsername());
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setPassword(PasswordUtil.hash(newPassword));
        updateById(user);
        log.info("重置密码: id={}, username={}", id, user.getUsername());
    }

    private UserRes toRes(SysUser user, Map<Long, String> deptMap) {
        UserRes res = new UserRes();
        BeanUtils.copyProperties(user, res);
        res.setDeptName(deptMap.get(user.getDeptId()));
        return res;
    }
}
