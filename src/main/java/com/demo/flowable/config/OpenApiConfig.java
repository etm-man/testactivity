package com.demo.flowable.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc / OpenAPI 文档配置。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flowableSystemOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Flowable 标准化流程系统 API")
                .description("流程定义 / 实例 / 任务 / 历史 / 身份 / 请假示例 等能力")
                .version("1.0.0")
                .contact(new Contact().name("flowable-system")));
    }
}
