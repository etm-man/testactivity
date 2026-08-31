package com.demo.flowable;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 标准化 Flowable 流程系统启动类。
 *
 * <p>技术栈：Java 25 / Spring Boot 4 / Flowable 8 / MyBatis-Plus / H2(默认) / MySQL(生产)。</p>
 */
@SpringBootApplication
@MapperScan("com.demo.flowable.mapper")
public class FlowableSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlowableSystemApplication.class, args);
    }
}
