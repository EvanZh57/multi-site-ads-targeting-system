package com.ads.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 媒体站 → 广告平台 的客户端：请求广告 + 上报曝光/点击。
 * 仅在配置了 app.slot.id 的媒体站启用。
 */
@Service
@ConditionalOnProperty(name = "app.slot.id")
public class MediaAdClient {

    private final RestTemplate rest;
    private final String baseUrl;
    private final String apiKey;
    private final long slotId;

    public MediaAdClient(RestTemplate rest,
                         @Value("${app.ad-platform.base-url}") String baseUrl,
                         @Value("${app.ad-platform.api-key}") String apiKey,
                         @Value("${app.slot.id}") long slotId) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.slotId = slotId;
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set(Contracts.API_KEY_HEADER, apiKey);
        return h;
    }

    /** 带用户标识向平台请求最相关的广告。 */
    public Contracts.AdServe requestAd(long userId) {
        try {
            HttpEntity<Void> entity = new HttpEntity<>(headers());
            ResponseEntity<Contracts.AdServe> resp = rest.exchange(
                    baseUrl + "/api/ad?userId=" + userId + "&slotId=" + slotId,
                    HttpMethod.GET, entity, Contracts.AdServe.class);
            return resp.getBody();
        } catch (Exception e) {
            return new Contracts.AdServe(null, null, null, null, null, null, null, 0);
        }
    }

    /** 上报曝光/点击（用于结算）。 */
    public void track(String type, Long adId, long userId) {
        if (adId == null) return;
        try {
            rest.postForObject(baseUrl + "/api/track",
                    new HttpEntity<>(new Contracts.Track(type, adId, slotId, userId), headers()), Map.class);
        } catch (Exception ignored) {
        }
    }
}
