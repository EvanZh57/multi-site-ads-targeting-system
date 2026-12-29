package com.ads.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 身份中心客户端：把运营账号令牌交给 SSO 做内省校验，判断该会话是否已被后续登录踢下线。
 * 下游服务（广告平台、电商商家页）在解析本地 JWT 之后，再据此确认会话仍然有效。
 */
@Service
public class SsoClient {

    private final RestTemplate rest;
    private final String baseUrl;

    public SsoClient(RestTemplate rest,
                     @Value("${app.sso.internal-url:http://localhost:8080}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    /** 会话是否仍然有效（签名、过期、会话版本均通过）。失败一律视为无效。 */
    public boolean isSessionValid(String token) {
        if (token == null || token.isEmpty()) return false;
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = rest.postForObject(
                    baseUrl + "/api/auth/introspect",
                    new HttpEntity<>(Map.of("token", token), h), Map.class);
            return resp != null && Boolean.TRUE.equals(resp.get("valid"));
        } catch (Exception e) {
            return false;
        }
    }
}
