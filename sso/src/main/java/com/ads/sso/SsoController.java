package com.ads.sso;

import com.ads.common.Contracts;
import com.ads.common.CurrentUser;
import com.ads.common.Jwt;
import com.ads.common.PasswordHash;
import com.ads.common.SsoInterceptor;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
public class SsoController {

    private static final long TTL_SECONDS = 24 * 3600;

    private final UserRepo repo;

    public SsoController(UserRepo repo) {
        this.repo = repo;
    }

    @GetMapping("/")
    public String home(HttpServletRequest req, Model m) {
        m.addAttribute("currentUser", SsoInterceptor.resolve(req));
        m.addAttribute("sites", List.of(
                Map.of("name", "电商网站", "url", "http://localhost:8081", "desc", "浏览商品、商家投放广告"),
                Map.of("name", "广告平台", "url", "http://localhost:8082", "desc", "会员/审核/兴趣档案/结算"),
                Map.of("name", "新闻网站", "url", "http://localhost:8083", "desc", "新闻资讯 + 广告位"),
                Map.of("name", "仿微博", "url", "http://localhost:8084", "desc", "图文信息流 + 广告位"),
                Map.of("name", "仿抖音", "url", "http://localhost:8085", "desc", "视频信息流 + 广告位")
        ));
        return "home";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String redirect, Model m) {
        m.addAttribute("redirect", redirect == null ? "" : redirect);
        return "login";
    }

    @GetMapping("/register")
    public String register(@RequestParam(required = false) String redirect, Model m) {
        m.addAttribute("redirect", redirect == null ? "" : redirect);
        return "register";
    }

    @PostMapping("/api/auth/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String redirect,
                          HttpServletResponse resp, Model m) {
        User u = repo.findByUsername(username);
        if (u == null || !PasswordHash.verify(password, u.passwordHash)) {
            m.addAttribute("error", "用户名或密码错误");
            m.addAttribute("redirect", redirect == null ? "" : redirect);
            return "login";
        }
        setCookie(resp, u);
        return "redirect:" + safeRedirect(redirect);
    }

    @PostMapping("/api/auth/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam(required = false) String displayName,
                             @RequestParam(required = false) String redirect,
                             HttpServletResponse resp, Model m) {
        String err = null;
        if (username == null || username.isBlank()) err = "用户名不能为空";
        else if (password == null || password.length() < 4) err = "密码至少 4 位";
        else if (repo.findByUsername(username) != null) err = "用户名已存在";
        if (err != null) {
            m.addAttribute("error", err);
            m.addAttribute("redirect", redirect == null ? "" : redirect);
            return "register";
        }
        String name = (displayName == null || displayName.isBlank()) ? username : displayName;
        User u = repo.save(new User(username, PasswordHash.hash(password), name));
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

    private void setCookie(HttpServletResponse resp, User u) {
        CurrentUser cu = new CurrentUser(u.id, u.username, u.displayName);
        String token = Jwt.sign(cu.toClaims(), Contracts.SSO_SECRET, TTL_SECONDS);
        Cookie c = new Cookie(Contracts.TOKEN_COOKIE, token);
        c.setPath("/");
        c.setMaxAge((int) TTL_SECONDS);
        c.setHttpOnly(true);
        resp.addCookie(c);
    }

    private String safeRedirect(String redirect) {
        if (redirect != null && redirect.startsWith("http://localhost")) return redirect;
        return "/";
    }
}
