package com.ads.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 注册身份解析拦截器（解析 uid2 与运营账号，不做强制跳转）。 */
@Configuration
public class SsoWebConfig implements WebMvcConfigurer {

    @Value("${spring.application.name:}")
    private String siteId;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SsoInterceptor(siteId)).addPathPatterns("/**");
    }
}
