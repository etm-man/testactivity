package com.demo.flowable.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.SimpleAsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * @Async 虚拟线程执行器配置。
 *
 * <p>通过 {@link AsyncConfigurer} 提供执行器（优先级最高），避免与 Flowable 自带的
 * "taskExecutor" 平台线程池同名冲突；每个异步任务在独立虚拟线程上执行。</p>
 *
 * <p>@Scheduled 定时任务不在此定义 scheduler bean，交由 Spring Boot 自动配置，
 * 由 {@code spring.threads.virtual.enabled=true} 使其运行在虚拟线程上。</p>
 */
@Slf4j
@Configuration
@EnableAsync
@EnableScheduling
public class ThreadPoolConfig implements AsyncConfigurer {

    @Override
    public Executor getAsyncExecutor() {
        return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("vtask-", 1).factory());
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new SimpleAsyncUncaughtExceptionHandler();
    }
}
