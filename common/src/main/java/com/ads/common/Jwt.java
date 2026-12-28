package com.ads.common;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 极简 JWT（HS256）工具，仅用 JDK 自带加密 + Jackson 序列化，无第三方依赖。
 */
public final class Jwt {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Jwt() {}

    public static String sign(Map<String, Object> claims, String secret, long ttlSeconds) {
        try {
            long now = System.currentTimeMillis() / 1000;
            Map<String, Object> payload = new LinkedHashMap<>(claims);
            payload.put("iat", now);
            payload.put("exp", now + ttlSeconds);

            String header = b64(MAPPER.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String body = b64(MAPPER.writeValueAsBytes(payload));
            String signingInput = header + "." + body;
            String sig = b64(hmac(signingInput, secret));
            return signingInput + "." + sig;
        } catch (Exception e) {
            throw new RuntimeException("JWT sign failed", e);
        }
    }

    /** 校验签名与过期时间；失败返回 null。 */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parse(String token, String secret) {
        if (token == null || token.isEmpty()) return null;
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;
            String signingInput = parts[0] + "." + parts[1];
            String expected = b64(hmac(signingInput, secret));
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) return null;

            Map<String, Object> payload = MAPPER.readValue(Base64.getUrlDecoder().decode(parts[1]), Map.class);
            long exp = payload.containsKey("exp") ? ((Number) payload.get("exp")).longValue() : 0L;
            if (exp < System.currentTimeMillis() / 1000) return null;
            return payload;
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] hmac(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private static String b64(byte[] b) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
