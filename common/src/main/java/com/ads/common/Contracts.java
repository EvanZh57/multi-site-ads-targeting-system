package com.ads.common;

/**
 * 跨站契约：共享常量与跨服务 DTO（各服务之间仅通过这些 HTTP 接口协作）。
 */
public final class Contracts {

    private Contracts() {}

    /** SSO JWT 签名密钥（演示用，正式环境应放配置/密钥中心）。 */
    public static final String SSO_SECRET = "multi-site-ads-demo-secret-2026";
    public static final String SSO_BASE_URL = "http://localhost:8080";
    public static final String TOKEN_COOKIE = "sso_token";

    /** 服务端到服务端鉴权使用的会员密钥请求头。 */
    public static final String API_KEY_HEADER = "X-Api-Key";

    // 角色
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_ADVERTISER = "ADVERTISER";
    public static final String ROLE_SLOT_PROVIDER = "SLOT_PROVIDER";

    // 会员类型
    public static final String MEMBER_ECOMMERCE = "ECOMMERCE";
    public static final String MEMBER_MEDIA = "MEDIA";

    // 广告状态
    public static final String AD_PENDING = "PENDING";
    public static final String AD_APPROVED = "APPROVED";
    public static final String AD_REJECTED = "REJECTED";

    // ---------- 跨服务 DTO ----------

    /** 电商 → 平台：上报用户浏览行为。 */
    public record BehaviorReport(long userId, long categoryId, String categoryName, String keywords,
                                 long productId, String productName, String eventType) {}

    /** 电商 → 平台：提交广告审核。 */
    public record AdSubmit(String title, String material, String image, String productName,
                           long categoryId, String categoryName, double totalBudget, double bidPrice,
                           String advertiserUsername) {}

    /** 平台 → 媒体：返回的最相关广告。 */
    public record AdServe(Long adId, String title, String material, String image, String productName,
                          String categoryName, Long slotId, double bidPrice) {}

    /** 媒体 → 平台：上报曝光/点击。 */
    public record Track(String type, Long adId, Long slotId, long userId) {}
}
