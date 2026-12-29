package com.ads.ecommerce;

import com.ads.common.Contracts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/** 电商 → 广告平台 的服务端客户端（用会员密钥鉴权）。 */
@Service
public class PlatformClient {

    private final RestTemplate rest;
    private final String baseUrl;
    private final String apiKey;

    public PlatformClient(RestTemplate rest,
                          @Value("${app.ad-platform.internal-url:http://localhost:8082}") String baseUrl,
                          @Value("${app.ad-platform.api-key}") String apiKey) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set(Contracts.API_KEY_HEADER, apiKey);
        return h;
    }

    public Map<String, Object> reportBehavior(Contracts.BehaviorReport r) {
        try {
            return rest.postForObject(baseUrl + "/api/behavior", new HttpEntity<>(r, headers()), Map.class);
        } catch (Exception e) {
            return Map.of("ok", false, "error", e.getMessage());
        }
    }

    public Map<String, Object> submitAd(Contracts.AdSubmit s) {
        try {
            return rest.postForObject(baseUrl + "/api/advertiser/ads", new HttpEntity<>(s, headers()), Map.class);
        } catch (Exception e) {
            return Map.of("ok", false, "error", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listAds(String username) {
        try {
            HttpEntity<Void> entity = new HttpEntity<>(headers());
            ResponseEntity<List> resp = rest.exchange(baseUrl + "/api/advertiser/ads?username=" + username,
                    HttpMethod.GET, entity, List.class);
            return resp.getBody() == null ? List.of() : (List<Map<String, Object>>) resp.getBody();
        } catch (Exception e) {
            return List.of();
        }
    }
}
