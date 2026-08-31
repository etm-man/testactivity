package com.demo.flowable.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.demo.flowable.common.constant.WfConstants;
import com.demo.flowable.common.context.UserContext;
import com.demo.flowable.common.exception.BusinessException;
import com.demo.flowable.common.result.PageResult;
import com.demo.flowable.common.result.ResultCode;
import com.demo.flowable.entity.LeaveApply;
import com.demo.flowable.entity.SysDept;
import com.demo.flowable.entity.SysUser;
import com.demo.flowable.mapper.LeaveApplyMapper;
import com.demo.flowable.req.instance.StartInstanceReq;
import com.demo.flowable.req.leave.LeaveQueryReq;
import com.demo.flowable.req.leave.LeaveSubmitReq;
import com.demo.flowable.res.instance.InstanceRes;
import com.demo.flowable.res.leave.LeaveRes;
import com.demo.flowable.service.LeaveApplyService;
import com.demo.flowable.service.SysDeptService;
import com.demo.flowable.service.SysUserService;
import com.demo.flowable.service.WfInstanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * 请假申请服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveApplyServiceImpl extends ServiceImpl<LeaveApplyMapper, LeaveApply> implements LeaveApplyService {

    private final WfInstanceService wfInstanceService;
    private final SysUserService userService;
    private final SysDeptService deptService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveRes submit(LeaveSubmitReq req) {
        String userId = UserContext.getUserId();
        SysUser user = userService.getByUsername(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "当前用户不存在");
        }
        SysDept dept = user.getDeptId() == null ? null : deptService.getById(user.getDeptId());

        LeaveApply apply = new LeaveApply();
        apply.setApplyUserId(userId);
        apply.setApplyUserName(user.getRealName());
        apply.setDeptId(user.getDeptId());
        apply.setDeptName(dept == null ? null : dept.getName());
        apply.setLeaveType(req.getLeaveType());
        apply.setDays(req.getDays());
        apply.setReason(req.getReason());
        apply.setStatus(1);
        save(apply);

        Map<String, Object> vars = new HashMap<>();
        vars.put(WfConstants.VAR_DAYS, req.getDays());
        vars.put(WfConstants.VAR_REASON, req.getReason());

        StartInstanceReq startReq = new StartInstanceReq();
        startReq.setProcessDefinitionKey(WfConstants.LEAVE_PROCESS_KEY);
        startReq.setBusinessKey(String.valueOf(apply.getId()));
        startReq.setInitiator(userId);
        startReq.setVariables(vars);
        InstanceRes instance = wfInstanceService.start(startReq);

        apply.setProcessInstanceId(instance.getId());
        updateById(apply);
        log.info("提交请假: id={}, processInstanceId={}, user={}", apply.getId(), instance.getId(), userId);
        return toRes(apply);
    }

    @Override
    public PageResult<LeaveRes> page(LeaveQueryReq req) {
        IPage<LeaveApply> page = lambdaQuery()
                .eq(req.getStatus() != null, LeaveApply::getStatus, req.getStatus())
                .eq(req.getApplyUserId() != null && !req.getApplyUserId().isBlank(),
                        LeaveApply::getApplyUserId, req.getApplyUserId())
                .orderByDesc(LeaveApply::getId)
                .page(new Page<>(req.getPageNum(), req.getPageSize()));
        return PageResult.of(page.getRecords().stream().map(this::toRes).toList(), page.getTotal(), req);
    }

    @Override
    public LeaveRes detail(Long id) {
        LeaveApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "请假单不存在");
        }
        return toRes(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id) {
        LeaveApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "请假单不存在");
        }
        if (apply.getStatus() != 1) {
            throw new BusinessException("只有审批中的单据可以撤销");
        }
        if (apply.getProcessInstanceId() != null) {
            wfInstanceService.terminate(apply.getProcessInstanceId(), "申请人撤销");
        }
        apply.setStatus(4);
        updateById(apply);
        log.info("撤销请假: id={}", id);
    }

    @Override
    public void markApproved(String processInstanceId) {
        lambdaUpdate()
                .eq(LeaveApply::getProcessInstanceId, processInstanceId)
                .set(LeaveApply::getStatus, 2)
                .update();
        log.info("流程结束，请假单通过: processInstanceId={}", processInstanceId);
    }

    private LeaveRes toRes(LeaveApply apply) {
        LeaveRes res = new LeaveRes();
        BeanUtils.copyProperties(apply, res);
        return res;
    }
}
