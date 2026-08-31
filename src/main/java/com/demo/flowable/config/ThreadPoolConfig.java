package com.demo.flowable.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置（生产级）。
 *
 * <p>请求处理由虚拟线程（{@code spring.threads.virtual.enabled=true}）承担；
 * 此处为异步/定时任务提供有界平台线程池：有界队列 + CallerRuns 背压 + 优雅停机。
 * 注意：平台线程池不会自动传播 ScopedValue（UserContext），异步任务需显式传递用户。</p>
 */
@Slf4j
@Configuration
@EnableAsync
@EnableScheduling
public class ThreadPoolConfig {

    @Value("${app.task-executor.core-pool-size:8}")
    private int taskCoreSize;

    @Value("${app.task-executor.max-pool-size:32}")
    private int taskMaxSize;

    @Value("${app.task-executor.queue-capacity:500}")
    private int taskQueueCapacity;

    @Value("${app.task-executor.keep-alive-seconds:60}")
    private int taskKeepAliveSeconds;

    @Value("${app.scheduler.pool-size:4}")
    private int schedulerPoolSize;

    /**
     * 普通异步任务线程池（@Async 默认使用）。
     * 有界队列防内存溢出；队列满时 CallerRuns 由提交线程执行（背压，不丢任务）；
     * 停机时等待在途任务完成（最多 30s）。
     */
    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(taskCoreSize);
        executor.setMaxPoolSize(taskMaxSize);
        executor.setQueueCapacity(taskQueueCapacity);
        executor.setKeepAliveSeconds(taskKeepAliveSeconds);
        executor.setThreadNamePrefix("task-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    /**
     * 定时任务线程池（@Scheduled 默认使用）。
     */
    @Bean("taskScheduler")
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(schedulerPoolSize);
        scheduler.setThreadNamePrefix("sched-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(30);
        scheduler.setRemoveOnCancelPolicy(true);
        scheduler.setErrorHandler(t -> log.error("定时任务执行异常", t));
        scheduler.initialize();
        return scheduler;
    }
}
