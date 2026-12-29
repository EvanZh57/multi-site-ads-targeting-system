package com.ads.common;

import java.util.LinkedHashMap;
import java.util.Map;

/** 从 uid2_token 解出的消费者伪匿名身份。 */
public record Uid2Identity(String uid2, String type, String label) {

    public static Uid2Identity from(Map<String, Object> claims) {
        if (claims == null) return null;
        String uid2 = (String) claims.get("uid2");
        if (uid2 == null || uid2.isEmpty()) return null;
        String type = (String) claims.get("type");
        String label = (String) claims.get("label");
        return new Uid2Identity(uid2, type, label);
    }

    public Map<String, Object> toClaims() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("uid2", uid2);
        m.put("type", type == null ? "" : type);
        m.put("label", label == null ? "" : label);
        return m;
    }
}
