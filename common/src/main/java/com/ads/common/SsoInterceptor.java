package com.ads.common;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 单点登录拦截器：校验共享 Cookie 里的 JWT，未登录则重定向到 SSO 登录页。
 * 跨站 API（/api/**）与静态资源放行，由各接口自行用会员密钥鉴权。
 */
public class SsoInterceptor implements HandlerInterceptor {

    public static final String ATTR = "currentUser";

    private final String ssoBaseUrl;

    public SsoInterceptor(String ssoBaseUrl) {
        this.ssoBaseUrl = ssoBaseUrl;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        String path = req.getRequestURI();
        boolean isApi = path.startsWith("/api/");
        boolean isStatic = path.startsWith("/css/") || path.startsWith("/js/")
                || path.startsWith("/img/") || path.startsWith("/favicon")
                || path.startsWith("/error");

        CurrentUser user = resolve(req);
        if (user != null) {
            req.setAttribute(ATTR, user);
            return true;
        }
        if (isApi || isStatic) {
            return true; // API 自行鉴权；静态资源公开
        }
        String full = req.getRequestURL().toString();
        if (req.getQueryString() != null) full += "?" + req.getQueryString();
        resp.sendRedirect(ssoBaseUrl + "/login?redirect=" + URLEncoder.encode(full, StandardCharsets.UTF_8));
        return false;
    }

    public static CurrentUser resolve(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (Contracts.TOKEN_COOKIE.equals(c.getName())) {
                Map<String, Object> claims = Jwt.parse(c.getValue(), Contracts.SSO_SECRET);
                return CurrentUser.from(claims);
            }
        }
        return null;
    }
}
