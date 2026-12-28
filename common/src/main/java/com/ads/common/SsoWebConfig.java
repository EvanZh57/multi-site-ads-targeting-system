package com.ads.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 注册 SSO 拦截器；业务站（电商/广告平台/媒体）通过扫描 com.ads 包启用。 */
@Configuration
public class SsoWebConfig implements WebMvcConfigurer {

    @Value("${app.sso.base-url:http://localhost:8080}")
    private String ssoBaseUrl;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SsoInterceptor(ssoBaseUrl)).addPathPatterns("/**");
    }
}
