package com.ads.common;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 消费站点的本地注册登录控制器（first-party）。
 * 提供「记住密码」一个选项，同时保留账号与密码；各站记住的内容按站点隔离。
 */
@Controller
@ConditionalOnProperty(name = "app.consumer-login", havingValue = "true")
public class SiteAuthController {

    private final SiteUserRepo repo;
    private final Uid2OperatorClient uid2Client;

    @Value("${app.site.name:本站}")
    private String siteName;

    @Value("${spring.application.name}")
    private String siteId;

    /** 允许作为登录后跳转目标的公共域名（含子域）；本地开发为 localhost。 */
    @Value("${app.public-domain:localhost}")
    private String publicDomain;
    /** 跨站共享登录态的 Cookie 域名；留空则按 host-only（本地开发）。生产如 .adtargetpro.site */
    @Value("${app.cookie-domain:}")
    private String cookieDomain;

    public SiteAuthController(SiteUserRepo repo, Uid2OperatorClient uid2Client) {
        this.repo = repo;
        this.uid2Client = uid2Client;
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String redirect, HttpServletRequest req, Model m) {
        m.addAttribute("siteName", siteName);
        m.addAttribute("redirect", redirect == null ? "" : redirect);
        m.addAttribute("rememberedAccount", getRemembered(req, Contracts.rememberAccountCookie(siteId)));
        m.addAttribute("rememberedPassword", getRemembered(req, Contracts.rememberPasswordCookie(siteId)));
        return "login";
    }

    @GetMapping("/register")
    public String register(@RequestParam(required = false) String redirect, Model m) {
        m.addAttribute("siteName", siteName);
        m.addAttribute("redirect", redirect == null ? "" : redirect);
        return "register";
    }

    @PostMapping("/api/auth/register")
    public String doRegister(@RequestParam String account,
                             @RequestParam String password,
                             @RequestParam(required = false) String displayName,
                             @RequestParam(required = false) String redirect,
                             HttpServletResponse resp, Model m) {
        Uid2.Normalized n = Uid2.normalize(account);
        String err = null;
        if (n == null) err = "邮箱或手机号格式不正确";
        else if (password == null || password.length() < 4) err = "密码至少 4 位";
        else if (repo.findByAccount(n.value()) != null) err = "该账号已在本站注册";
        if (err != null) {
            m.addAttribute("error", err);
            m.addAttribute("siteName", siteName);
            m.addAttribute("redirect", redirect == null ? "" : redirect);
            return "register";
        }
        String label = Uid2.maskedDisplay(n.type(), account);
        // 昵称选填：未填时把默认账户名（用户输入的邮箱或手机号）写入库中作为展示名
        String name = (displayName == null || displayName.isBlank()) ? account.trim() : displayName.trim();
        try {
            repo.save(new SiteUser(n.value(), PasswordHash.hash(password), name, label));
        } catch (DataIntegrityViolationException ex) {
            // 并发下两个请求同时通过 findByAccount 检查，唯一索引在这里兜底
            m.addAttribute("error", "该账号已在本站注册");
            m.addAttribute("siteName", siteName);
            m.addAttribute("redirect", redirect == null ? "" : redirect);
            return "register";
        }
        setUid2Cookie(resp, account, name);
        return "redirect:" + safe(redirect);
    }

    @PostMapping("/api/auth/login")
    public String doLogin(@RequestParam String account,
                          @RequestParam String password,
                          @RequestParam(required = false) boolean rememberPassword,
                          @RequestParam(required = false) String redirect,
                          HttpServletResponse resp, Model m) {
        Uid2.Normalized n = Uid2.normalize(account);
        SiteUser u = (n == null) ? null : repo.findByAccount(n.value());
        if (u == null || !PasswordHash.verify(password, u.passwordHash)) {
            m.addAttribute("error", "账号或密码错误");
            m.addAttribute("siteName", siteName);
            m.addAttribute("redirect", redirect == null ? "" : redirect);
            return "login";
        }
        if (rememberPassword) setRemembered(resp, account, password);
        else clearRemembered(resp);
        // 旧数据没有昵称（展示名仍是掩码账号）时，回填默认账户名
        String name = u.displayName;
        if (name == null || name.isBlank() || name.equals(u.label)) {
            name = account.trim();
            u.displayName = name;
            repo.save(u);
        }
        setUid2Cookie(resp, account, name);
        return "redirect:" + safe(redirect);
    }

    @GetMapping("/api/auth/logout")
    public String logout(HttpServletResponse resp) {
        removeCookie(resp, Contracts.uid2Cookie(siteId));
        // 顺带清理旧版本遗留的跨站共享登录 Cookie
        removeCookie(resp, Contracts.UID2_COOKIE);
        return "redirect:/";
    }

    private void setUid2Cookie(HttpServletResponse resp, String emailOrPhone, String displayName) {
        String token = uid2Client.exchange(emailOrPhone);
        if (token == null) return;
        // 把展示名（昵称或默认账户名）写入令牌的 label 字段并重新签名，
        // 页面和评论作者统一读取 uid2 身份里的 label，跨站共享同一登录态时展示一致。
        token = withLabel(token, displayName);
        // 登录态按站点隔离：只写本站的 Cookie，其他站点保持未登录
        Cookie c = new Cookie(Contracts.uid2Cookie(siteId), token);
        c.setPath("/");
        if (cookieDomain != null && !cookieDomain.isBlank()) c.setDomain(cookieDomain);
        // 会话 Cookie：关闭浏览器即失效
        c.setMaxAge(-1);
        c.setHttpOnly(true);
        resp.addCookie(c);
    }

    /** 用展示名替换 uid2 令牌中的 label 并重新签名，保持 uid2 与类型不变。 */
    private String withLabel(String token, String displayName) {
        if (displayName == null || displayName.isBlank()) return token;
        Uid2Identity id = Uid2Identity.from(Jwt.parse(token, Contracts.UID2_SECRET));
        if (id == null) return token;
        String trimmed = displayName.trim();
        if (trimmed.equals(id.label())) return token;
        return Jwt.sign(new Uid2Identity(id.uid2(), id.type(), trimmed).toClaims(),
                Contracts.UID2_SECRET, 30L * 24 * 3600);
    }

    private void setRemembered(HttpServletResponse resp, String account, String password) {
        setRememberedCookie(resp, Contracts.rememberAccountCookie(siteId), account);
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

    private String safe(String redirect) {
        if (redirect != null && isAllowed(redirect)) return redirect;
        return "/";
    }

    private boolean isAllowed(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return false;
        return url.contains("localhost") || url.contains(publicDomain);
    }
}
