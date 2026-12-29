package com.ads.sso;

import com.ads.common.Contracts;
import com.ads.common.CurrentUser;
import com.ads.common.Jwt;
import com.ads.common.PasswordHash;
import com.ads.common.SsoInterceptor;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 运营账号登录（系统管理员/广告投放商/广告位提供者）。
 * 运营账号由种子预置，不开放注册。提供「记住密码」一个选项，同时保留账号与密码。
 */
@Controller
public class SsoController {

    private static final long TTL_SECONDS = 30L * 24 * 3600;

    private final UserRepo repo;

    @Value("${spring.application.name}")
    private String siteId;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomUrl;
    @Value("${app.ad-platform.base-url:http://localhost:8082}")
    private String adUrl;
    @Value("${app.news.base-url:http://localhost:8083}")
    private String newsUrl;
    @Value("${app.weibo.base-url:http://localhost:8084}")
    private String weiboUrl;
    @Value("${app.douyin.base-url:http://localhost:8085}")
    private String douyinUrl;
    /** 允许作为登录后跳转目标的公共域名（含子域）；本地开发为 localhost。 */
    @Value("${app.public-domain:localhost}")
    private String publicDomain;
    /** 跨站共享登录态的 Cookie 域名；留空则按 host-only（本地开发）。生产如 .adtargetpro.site */
    @Value("${app.cookie-domain:}")
    private String cookieDomain;

    public SsoController(UserRepo repo) {
        this.repo = repo;
    }

    @GetMapping("/")
    public String home(HttpServletRequest req, Model m) {
        m.addAttribute("currentUser", SsoInterceptor.resolve(req));
        m.addAttribute("sites", List.of(
                Map.of("name", "优选商城", "url", ecomUrl, "desc", "正品好物，天天低价", "color", "#ea580c", "icon", "🛒"),
                Map.of("name", "广告平台", "url", adUrl, "desc", "一站式广告投放与数据管理", "color", "#7c3aed", "icon", "📊"),
                Map.of("name", "每日新闻", "url", newsUrl, "desc", "看天下，知热点", "color", "#2563eb", "icon", "📰"),
                Map.of("name", "微视界", "url", weiboUrl, "desc", "分享新鲜事", "color", "#e11d48", "icon", "💬"),
                Map.of("name", "抖不停", "url", douyinUrl, "desc", "记录美好生活", "color", "#fe2c55", "icon", "🎵")
        ));
        return "home";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String redirect, HttpServletRequest req, Model m) {
        m.addAttribute("redirect", redirect == null ? "" : redirect);
        m.addAttribute("rememberedAccount", getRemembered(req, Contracts.rememberAccountCookie(siteId)));
        m.addAttribute("rememberedPassword", getRemembered(req, Contracts.rememberPasswordCookie(siteId)));
        return "login";
    }

    @PostMapping("/api/auth/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) boolean rememberPassword,
                          @RequestParam(required = false) String redirect,
                          HttpServletResponse resp, Model m) {
        User u = repo.findByUsername(username);
        if (u == null || !PasswordHash.verify(password, u.passwordHash)) {
            m.addAttribute("error", "用户名或密码错误");
            m.addAttribute("redirect", redirect == null ? "" : redirect);
            return "login";
        }
        if (rememberPassword) setRemembered(resp, username, password);
        else clearRemembered(resp);
        // 每次登录自增会话版本：新会话签发后，其它设备上的旧会话随之失效（异地登录踢出）
        u.sessionVersion += 1;
        repo.save(u);
        setCookie(resp, u);
        return "redirect:" + safeRedirect(redirect);
    }

    @GetMapping("/api/auth/logout")
    public String logout(HttpServletResponse resp) {
        Cookie c = new Cookie(Contracts.TOKEN_COOKIE, "");
        c.setPath("/");
        c.setMaxAge(0);
        resp.addCookie(c);
        return "redirect:/login";
    }

    @GetMapping("/api/auth/me")
    @ResponseBody
    public CurrentUser me(HttpServletRequest req) {
        return SsoInterceptor.resolve(req);
    }

    /**
     * 令牌内省（服务端到服务端）：校验签名与过期，并比对令牌中的会话版本与当前版本，
     * 供下游服务判断一次登录是否已被后续登录踢下线。
     */
    @PostMapping("/api/auth/introspect")
    @ResponseBody
    public Map<String, Object> introspect(@RequestBody Map<String, Object> body) {
        String token = body == null ? null : (String) body.get("token");
        Map<String, Object> claims = token == null ? null : Jwt.parse(token, Contracts.SSO_SECRET);
        if (claims == null) return Map.of("valid", false);
        long id = claims.containsKey("sub") ? ((Number) claims.get("sub")).longValue() : 0L;
        long sv = claims.containsKey("sv") ? ((Number) claims.get("sv")).longValue() : 0L;
        User u = repo.findById(id).orElse(null);
        if (u == null) return Map.of("valid", false);
        return Map.of("valid", sv == u.sessionVersion);
    }

    private void setCookie(HttpServletResponse resp, User u) {
        CurrentUser cu = new CurrentUser(u.id, u.username, u.displayName, u.sessionVersion);
        String token = Jwt.sign(cu.toClaims(), Contracts.SSO_SECRET, TTL_SECONDS);
        Cookie c = new Cookie(Contracts.TOKEN_COOKIE, token);
        c.setPath("/");
        if (cookieDomain != null && !cookieDomain.isBlank()) c.setDomain(cookieDomain);
        // 会话 Cookie：关闭浏览器即失效
        c.setMaxAge(-1);
        c.setHttpOnly(true);
        resp.addCookie(c);
    }

    private void setRemembered(HttpServletResponse resp, String username, String password) {
        setRememberedCookie(resp, Contracts.rememberAccountCookie(siteId), username);
        setRememberedCookie(resp, Contracts.rememberPasswordCookie(siteId), password);
    }

    private void setRememberedCookie(HttpServletResponse resp, String name, String value) {
        Cookie c = new Cookie(name, URLEncoder.encode(value, StandardCharsets.UTF_8));
        c.setPath("/");
        c.setMaxAge(365 * 24 * 3600);
        resp.addCookie(c);
    }

    private void clearRemembered(HttpServletResponse resp) {
        removeCookie(resp, Contracts.rememberAccountCookie(siteId));
        removeCookie(resp, Contracts.rememberPasswordCookie(siteId));
    }

    private void removeCookie(HttpServletResponse resp, String name) {
        Cookie c = new Cookie(name, "");
        c.setPath("/");
        c.setMaxAge(0);
        resp.addCookie(c);
    }

    private String getRemembered(HttpServletRequest req, String name) {
        Cookie[] cs = req.getCookies();
        if (cs != null) {
            for (Cookie c : cs) {
                if (name.equals(c.getName())) {
                    try {
                        return URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return "";
    }

    private String safeRedirect(String redirect) {
        if (redirect != null && isAllowed(redirect)) return redirect;
        // 运营账号登录后直接进入广告平台，由平台按角色跳转到对应工作台
        return adUrl + "/";
    }

    private boolean isAllowed(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return false;
        return url.contains("localhost") || url.contains(publicDomain);
    }
}
