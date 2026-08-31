package com.demo.flowable.config;

import com.demo.flowable.common.util.JwtUtil;
import com.demo.flowable.config.filter.AuthFilter;
import com.demo.flowable.config.filter.TraceIdFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.ObjectMapper;

/**
 * Web MVC 配置：过滤器（traceId + 认证/ScopedValue 绑定 + 401 拦截）、CORS。
 * 鉴权不再使用拦截器，统一由 AuthFilter 处理。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final boolean authEnabled;

    public WebMvcConfig(JwtUtil jwtUtil, ObjectMapper objectMapper,
                        @Value("${app.auth-enabled:true}") boolean authEnabled) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
        this.authEnabled = authEnabled;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /** traceId 过滤器，最高优先级，保证全链路 MDC 可用 */
    @Bean
    public FilterRegistrationBean<TraceIdFilter> traceIdFilterRegistration() {
        FilterRegistrationBean<TraceIdFilter> reg = new FilterRegistrationBean<>(new TraceIdFilter());
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE);
        reg.addUrlPatterns("/*");
        return reg;
    }

    /** 认证过滤器：解析用户绑定 ScopedValue；未认证直接返回统一 401 */
    @Bean
    public FilterRegistrationBean<AuthFilter> authFilterRegistration() {
        FilterRegistrationBean<AuthFilter> reg = new FilterRegistrationBean<>(
                new AuthFilter(jwtUtil, objectMapper, authEnabled));
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        reg.addUrlPatterns("/*");
        return reg;
    }
}
