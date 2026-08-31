package com.demo.flowable.config;

import com.demo.flowable.flowable.listener.GlobalEventListener;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Flowable 引擎配置。
 */
@Configuration
public class FlowableConfig {

    /**
     * 注册全局事件监听器（只追加用户监听器，不影响引擎默认分发器）。
     */
    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration> processEngineConfigurer() {
        return configuration -> configuration.setEventListeners(List.of(new GlobalEventListener()));
    }
}
