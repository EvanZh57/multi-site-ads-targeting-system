package com.ads.common;

import java.util.LinkedHashMap;
import java.util.Map;

/** 从 JWT 解析出的当前登录用户。 */
public record CurrentUser(long id, String username, String displayName) {

    public static CurrentUser from(Map<String, Object> claims) {
        if (claims == null) return null;
        long id = claims.containsKey("sub") ? ((Number) claims.get("sub")).longValue() : 0L;
        String username = (String) claims.get("username");
        String displayName = (String) claims.get("displayName");
        return new CurrentUser(id, username, displayName);
    }

    public Map<String, Object> toClaims() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sub", id);
        m.put("username", username == null ? "" : username);
        m.put("displayName", displayName == null ? "" : displayName);
        return m;
    }
}
