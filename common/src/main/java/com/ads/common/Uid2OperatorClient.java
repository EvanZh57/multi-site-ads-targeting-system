package com.ads.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * UID2 算子客户端：消费站点把用户的邮箱/手机号交给身份中心，换回一个 uid2_token。
 * 只在配置了 app.consumer-login=true 的站点启用。
 */
@Service
@ConditionalOnProperty(name = "app.consumer-login", havingValue = "true")
public class Uid2OperatorClient {

    private final RestTemplate rest;
    private final String baseUrl;
    private final String apiKey;

    public Uid2OperatorClient(RestTemplate rest,
                              @Value("${app.uid2-operator.base-url:http://localhost:8080}") String baseUrl,
                              @Value("${app.ad-platform.api-key}") String apiKey) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    /** 返回 uid2_token，失败返回 null。 */
    public String exchange(String emailOrPhone) {
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.set(Contracts.API_KEY_HEADER, apiKey);
            Map<String, Object> body = Map.of("emailOrPhone", emailOrPhone);
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = rest.postForObject(
                    baseUrl + "/api/uid2/token", new HttpEntity<>(body, h), Map.class);
            if (resp != null && Boolean.TRUE.equals(resp.get("ok"))) {
                return (String) resp.get("uid2Token");
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
