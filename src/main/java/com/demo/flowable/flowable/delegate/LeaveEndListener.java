package com.demo.flowable.flowable.delegate;

import com.demo.flowable.service.LeaveApplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

/**
 * 请假流程结束监听器：流程正常结束时将单据置为“已通过”。
 *
 * <p>在 BPMN 结束事件中通过 {@code delegateExpression="${leaveEndListener}"} 引用。</p>
 */
@Slf4j
@Component("leaveEndListener")
@RequiredArgsConstructor
public class LeaveEndListener implements ExecutionListener {

    private final LeaveApplyService leaveApplyService;

    @Override
    public void notify(DelegateExecution execution) {
        leaveApplyService.markApproved(execution.getProcessInstanceId());
    }
}
