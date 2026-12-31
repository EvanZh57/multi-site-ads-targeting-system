package com.ads.common;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 身份解析拦截器：把两种身份解析出来放进请求属性，不做强制跳转。
 *   - 运营账号：sso_token Cookie（管理员/投放商/广告位提供者），见 {@link CurrentUser}；
 *   - 消费者伪匿名身份：uid2_token Cookie（UID2.0 风格），见 {@link Uid2Identity}。
 * 需要登录的保护页面由各控制器自行判定并跳转。
 */
public class SsoInterceptor implements HandlerInterceptor {

    public static final String ATTR = "currentUser";
    public static final String UID2_ATTR = "consumerUid2";

    /** 本站登录态 Cookie 名（uid2_token_<siteId>），各站点互不共享。 */
    private final String uid2CookieName;

    public SsoInterceptor(String siteId) {
        this.uid2CookieName = (siteId == null || siteId.isBlank())
                ? Contracts.UID2_COOKIE : Contracts.uid2Cookie(siteId);
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        req.setAttribute(UID2_ATTR, resolveUid2(req, uid2CookieName));
        req.setAttribute(ATTR, resolve(req));
        return true;
    }

    /** 解析运营账号身份。 */
    public static CurrentUser resolve(HttpServletRequest req) {
        String token = cookieValue(req, Contracts.TOKEN_COOKIE);
        if (token == null) return null;
        Map<String, Object> claims = Jwt.parse(token, Contracts.SSO_SECRET);
        return CurrentUser.from(claims);
    }

    /** 解析消费者 uid2 伪匿名身份（只读本站的登录 Cookie）。 */
    public static Uid2Identity resolveUid2(HttpServletRequest req, String cookieName) {
        String token = cookieValue(req, cookieName);
        if (token == null) return null;
        Map<String, Object> claims = Jwt.parse(token, Contracts.UID2_SECRET);
        return Uid2Identity.from(claims);
    }

    /** 跳转到运营账号登录页。 */
    public static void redirectToLogin(HttpServletRequest req, HttpServletResponse resp, String ssoBaseUrl) {
        try {
            String full = req.getRequestURL().toString();
            if (req.getQueryString() != null) full += "?" + req.getQueryString();
            resp.sendRedirect(ssoBaseUrl + "/login?redirect=" + URLEncoder.encode(full, StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }

    /** 读取运营账号令牌原文（用于服务端内省校验）。 */
    public static String tokenValue(HttpServletRequest req) {
        return cookieValue(req, Contracts.TOKEN_COOKIE);
    }

    private static String cookieValue(HttpServletRequest req, String name) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
