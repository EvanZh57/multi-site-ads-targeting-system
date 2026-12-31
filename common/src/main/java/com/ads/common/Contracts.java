package com.ads.common;

/**
 * 跨站契约：共享常量与跨服务 DTO（各服务之间仅通过这些 HTTP 接口协作）。
 */
public final class Contracts {

    private Contracts() {}

    /** SSO 运营账号 JWT 签名密钥（演示用，正式环境应放配置/密钥中心）。 */
    public static final String SSO_SECRET = "multi-site-ads-demo-secret-2026";
    /** UID2 算子密钥：既用于派生 raw_uid2，也用于签发 uid2_token。 */
    public static final String UID2_SECRET = "multi-site-ads-uid2-salt-2026";
    public static final String SSO_BASE_URL = "http://localhost:8080";
    public static final String TOKEN_COOKIE = "sso_token";
    public static final String UID2_COOKIE = "uid2_token";
    /** 未登录游客购物车：记录商品 id 列表，登录后合并进账号购物车。 */
    public static final String GUEST_CART_COOKIE = "guest_cart";
    /** 「记住密码」：记住账号用的 Cookie。 */
    public static final String REMEMBER_ACCOUNT_COOKIE = "remember_account";
    /** 「记住密码」：记住密码用的 Cookie。 */
    public static final String REMEMBER_PASSWORD_COOKIE = "remember_password";

    /**
     * 记住密码的 Cookie 名称按站点隔离：各站登录都提供该功能，但本站记住的账号与密码
     * 只在本站生效，不会出现在其他站点的登录框里（localhost 下 Cookie 按域名共享，须用站点名区分）。
     */
    public static String rememberAccountCookie(String siteId) {
        return REMEMBER_ACCOUNT_COOKIE + "_" + siteId;
    }

    public static String rememberPasswordCookie(String siteId) {
        return REMEMBER_PASSWORD_COOKIE + "_" + siteId;
    }

    /**
     * 消费站点的登录态 Cookie 名称按站点隔离：Cookie 不区分端口，localhost 与同域部署下
     * 各站共用同一个域名，用站点名区分才能做到在一个站点登录不会让其他站点也变成已登录。
     */
    public static String uid2Cookie(String siteId) {
        return UID2_COOKIE + "_" + siteId;
    }

    /** 各消费站点的会员密钥，UID2 算子据此校验调用方。 */
    public static final java.util.Set<String> SITE_API_KEYS = java.util.Set.of(
            "ecom-api-key-2026", "media-news-key-2026", "media-weibo-key-2026", "media-douyin-key-2026");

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

    /** 电商 → 平台：上报用户浏览行为（uid2 为伪匿名身份）。 */
    public record BehaviorReport(String uid2, long categoryId, String categoryName, String keywords,
                                 long productId, String productName, String eventType) {}

    /** 电商 → 平台：提交广告审核。 */
    public record AdSubmit(String title, String material, String image, String productName,
                           long categoryId, String categoryName, double totalBudget, double bidPrice,
                           String advertiserUsername) {}

    /** 平台 → 媒体：返回的最相关广告。 */
    public record AdServe(Long adId, String title, String material, String image, String productName,
                          String categoryName, Long slotId, double bidPrice) {}

    /** 媒体 → 平台：上报曝光/点击（uid2 为伪匿名身份）。 */
    public record Track(String type, Long adId, Long slotId, String uid2) {}
}
