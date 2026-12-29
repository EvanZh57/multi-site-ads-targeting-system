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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 媒体站 → 广告平台 的客户端：请求广告 + 上报曝光/点击。
 * 仅在配置了 app.slot.ids（本站在平台注册的多个广告位，逗号分隔）的媒体站启用，
 * 每个广告位对应页面上的一个位置，实现位置多样性。
 */
@Service
@ConditionalOnProperty(name = "app.slot.ids")
public class MediaAdClient {

    private final RestTemplate rest;
    private final String baseUrl;
    private final String apiKey;
    private final List<Long> slotIds;

    public MediaAdClient(RestTemplate rest,
                         @Value("${app.ad-platform.internal-url:http://localhost:8082}") String baseUrl,
                         @Value("${app.ad-platform.api-key}") String apiKey,
                         @Value("${app.slot.ids}") String slotIdsCsv) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.slotIds = parseIds(slotIdsCsv);
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set(Contracts.API_KEY_HEADER, apiKey);
        return h;
    }

    /** 按配置的广告位顺序，为每个位置各请求一条最相关的广告。 */
    public List<Contracts.AdServe> requestAds(String uid2) {
        List<Contracts.AdServe> out = new ArrayList<>();
        for (Long slotId : slotIds) out.add(requestAd(uid2, slotId));
        return out;
    }

    /** 带 uid2（伪匿名身份）向平台请求指定广告位的最相关广告。 */
    public Contracts.AdServe requestAd(String uid2, long slotId) {
        try {
            HttpEntity<Void> entity = new HttpEntity<>(headers());
            ResponseEntity<Contracts.AdServe> resp = rest.exchange(
                    baseUrl + "/api/ad?uid2=" + urlEncode(uid2) + "&slotId=" + slotId,
                    HttpMethod.GET, entity, Contracts.AdServe.class);
            return resp.getBody();
        } catch (Exception e) {
            return new Contracts.AdServe(null, null, null, null, null, null, null, 0);
        }
    }

    /** 上报曝光/点击（用于结算），需要带上具体的广告位。 */
    public void track(String type, Long adId, Long slotId, String uid2) {
        if (adId == null) return;
        try {
            rest.postForObject(baseUrl + "/api/track",
                    new HttpEntity<>(new Contracts.Track(type, adId, slotId, uid2), headers()), Map.class);
        } catch (Exception ignored) {
        }
    }

    private List<Long> parseIds(String csv) {
        List<Long> list = new ArrayList<>();
        if (csv == null || csv.isBlank()) return list;
        for (String s : csv.split(",")) {
            try {
                list.add(Long.parseLong(s.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return list;
    }

    private String urlEncode(String s) {
        if (s == null) return "";
        try {
            return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            return s;
        }
    }
}
