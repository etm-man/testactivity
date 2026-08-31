package com.demo.flowable.flowable.listener;

import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.delegate.event.FlowableEvent;
import org.flowable.common.engine.api.delegate.event.FlowableEventListener;

/**
 * 全局流程事件监听器：记录流程生命周期关键事件，便于审计与扩展。
 *
 * <p>仅打印事件类型，避免依赖具体事件子类的 API；需要更细粒度信息时可按事件类型展开。</p>
 */
@Slf4j
public class GlobalEventListener implements FlowableEventListener {

    @Override
    public void onEvent(FlowableEvent event) {
        log.info("[流程事件] type={}", event.getType());
    }

    @Override
    public boolean isFailOnException() {
        // 监听器异常不影响流程主链路
        return false;
    }

    @Override
    public boolean isFireOnTransactionLifecycleEvent() {
        return false;
    }

    @Override
    public String getOnTransaction() {
        return null;
    }
}
