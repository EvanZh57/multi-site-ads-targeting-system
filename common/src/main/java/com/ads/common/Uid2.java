package com.ads.common;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * UID2.0 风格的伪匿名身份：用邮箱或手机号派生一个跨站一致的哈希 ID。
 * 参考 UID2.0 的核心思想，做了简化：归一化后 HMAC-SHA256 得到 raw_uid2，
 * 站点之间共享的是这个哈希，无法反推原始邮箱手机号。
 */
public final class Uid2 {

    private Uid2() {}

    public static final String TYPE_EMAIL = "EMAIL";
    public static final String TYPE_PHONE = "PHONE";

    /** 归一化结果：类型 + 可哈希的值。 */
    public record Normalized(String type, String value) {}

    /** 识别邮箱还是手机号，并归一化。 */
    public static Normalized normalize(String input) {
        if (input == null) return null;
        String s = input.trim();
        if (s.isEmpty()) return null;
        if (s.contains("@")) {
            return new Normalized(TYPE_EMAIL, "email:" + s.toLowerCase());
        }
        String digits = s.replaceAll("[^0-9]", "");
        if (digits.length() < 5) return null;
        return new Normalized(TYPE_PHONE, "phone:" + digits);
    }

    /** 由归一化值计算 raw_uid2（HMAC-SHA256 的 hex）。 */
    public static String rawUid2(String secret, Normalized n) {
        return hmacHex(secret, n.value());
    }

    /** 掩码展示，不暴露完整邮箱手机号。 */
    public static String maskedDisplay(String type, String input) {
        if (input == null) return "";
        String s = input.trim();
        if (TYPE_EMAIL.equals(type) && s.contains("@")) {
            int at = s.indexOf('@');
            String local = s.substring(0, at);
            if (local.length() <= 2) return s.charAt(0) + "***@" + s.substring(at + 1);
            return local.charAt(0) + "***" + local.charAt(local.length() - 1) + "@" + s.substring(at + 1);
        }
        String digits = s.replaceAll("[^0-9]", "");
        if (digits.length() >= 7) {
            return digits.substring(0, 3) + "****" + digits.substring(digits.length() - 4);
        }
        return "已授权用户";
    }

    /** uid2 截断展示。 */
    public static String shortUid2(String uid2) {
        if (uid2 == null || uid2.length() <= 12) return uid2;
        return uid2.substring(0, 12);
    }

    private static String hmacHex(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] out = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("UID2 hash failed", e);
        }
    }
}
