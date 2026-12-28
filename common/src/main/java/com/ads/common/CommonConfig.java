package com.ads.common;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/** 共享的 Web/客户端配置（业务站扫描 com.ads 包时启用）。 */
@Configuration
public class CommonConfig {

    /** 跨服务调用使用的 RestTemplate（带 Spring Boot 自动配置的消息转换器）。 */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
}
