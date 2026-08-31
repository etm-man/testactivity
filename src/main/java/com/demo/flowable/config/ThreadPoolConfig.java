package com.demo.flowable.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.ThreadPoolExecutor;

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
public class ThreadPoolConfig {

    /**
     * 虚拟线程执行器 - 用于Flowable异步作业及绝大多数IO密集型业务
     * VirtualThreadTaskExecutor是Spring Framework 6.1+提供的官方实现[reference:8][reference:9]
     */
    @Bean("virtualTaskExecutor")
    public TaskExecutor virtualTaskExecutor() {
        VirtualThreadTaskExecutor executor = new VirtualThreadTaskExecutor("vt-");
        // VirtualThreadTaskExecutor仅支持配置线程名前缀[reference:10]
        // 如需更复杂功能（并发限制、任务装饰），可使用SimpleAsyncTaskExecutor.setVirtualThreads(true)[reference:11]
        return executor;
    }

    /**
     * CPU密集型任务专用线程池
     * 线程数 = CPU核心数 × 0.7~0.8（预留20-30%给系统调度和虚拟线程载体）[reference:17]
     */
    @Bean("cpuBoundTaskExecutor")
    public ThreadPoolTaskExecutor cpuBoundTaskExecutor() {
        int cpuCores = Runtime.getRuntime().availableProcessors();
        int corePoolSize = Math.max(2, (int) (cpuCores * 0.7));
        int maxPoolSize = Math.max(2, (int) (cpuCores * 0.8));

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(200);              // 排队队列容量
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("cpu-bound-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy()); // 生产推荐：调用者运行策略
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }


    @Bean(name = "taskScheduler")
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(8);                              // 默认仅为1[reference:21][reference:22]
        scheduler.setThreadNamePrefix("scheduler-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true);   // 关闭时等待任务完成[reference:23]
        scheduler.setAwaitTerminationSeconds(30);
        scheduler.setRemoveOnCancelPolicy(true);               // 取消时从队列移除
        scheduler.initialize();
        return scheduler;
    }
}
