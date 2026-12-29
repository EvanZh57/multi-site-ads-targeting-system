package com.ads.ecommerce;

import com.ads.common.Categories;
import com.ads.common.Contracts;
import com.ads.common.CurrentUser;
import com.ads.common.SsoClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.ecommerce.entities.BehaviorLog;
import com.ads.ecommerce.entities.CartItem;
import com.ads.ecommerce.entities.Merchant;
import com.ads.ecommerce.entities.Product;
import com.ads.ecommerce.repos.BehaviorLogRepo;
import com.ads.ecommerce.repos.CartItemRepo;
import com.ads.ecommerce.repos.MerchantRepo;
import com.ads.ecommerce.repos.ProductRepo;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class EcommerceController {

    private final ProductRepo productRepo;
    private final MerchantRepo merchantRepo;
    private final BehaviorLogRepo behaviorRepo;
    private final CartItemRepo cartItemRepo;
    private final PlatformClient platform;
    private final SsoClient ssoClient;

    @Value("${app.sso.base-url:http://localhost:8080}")
    private String ssoBaseUrl;

    public EcommerceController(ProductRepo productRepo, MerchantRepo merchantRepo,
                               BehaviorLogRepo behaviorRepo, CartItemRepo cartItemRepo,
                               PlatformClient platform, SsoClient ssoClient) {
        this.productRepo = productRepo;
        this.merchantRepo = merchantRepo;
        this.behaviorRepo = behaviorRepo;
        this.cartItemRepo = cartItemRepo;
        this.platform = platform;
        this.ssoClient = ssoClient;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) String q,
                       HttpServletRequest req, HttpServletResponse resp, Model m) {
        // 登录后把未登录期间加入的游客购物车合并进账号购物车
        mergeGuestCart(req, resp);
        List<Product> products;
        if (categoryId != null) products = productRepo.findByCategoryId(categoryId);
        else if (q != null && !q.isBlank()) products = productRepo.findByNameContainingIgnoreCase(q.trim());
        else products = productRepo.findAll();
        // 搜索行为：权重 +2，关键词取自查询词和命中商品
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (q != null && !q.isBlank() && c != null && !products.isEmpty()) {
            Product first = products.get(0);
            Categories.Category cat = Categories.byId(first.categoryId);
            String kw = q.trim() + " " + cat.keywords();
            platform.reportBehavior(new Contracts.BehaviorReport(c.uid2(), first.categoryId, first.categoryName,
                    kw, first.id, first.name, "search"));
            behaviorRepo.save(new BehaviorLog(c.uid2(), first.id, first.categoryId, first.categoryName, kw, "search"));
        }
        m.addAttribute("products", products);
        m.addAttribute("categories", Categories.ALL);
        m.addAttribute("categoryId", categoryId);
        m.addAttribute("q", q == null ? "" : q);
        return "index";
    }

    @GetMapping("/product/{id}")
    public String product(@PathVariable Long id, HttpServletRequest req, Model m) {
        Product p = productRepo.findById(id).orElse(null);
        if (p == null) return "redirect:/";
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) {
            Categories.Category cat = Categories.byId(p.categoryId);
            String kw = cat.keywords() + " " + p.name;
            // 实时上报浏览行为到广告平台，用 uid2 标识用户
            platform.reportBehavior(new Contracts.BehaviorReport(c.uid2(), p.categoryId, p.categoryName,
                    kw, p.id, p.name, "view"));
            behaviorRepo.save(new BehaviorLog(c.uid2(), p.id, p.categoryId, p.categoryName, kw, "view"));
        }
        m.addAttribute("p", p);
        return "product";
    }

    /** 点击商品卡片：权重 +3，随后跳转详情页（详情页再计一次浏览 +1）。 */
    @GetMapping("/click/{id}")
    public String click(@PathVariable Long id, HttpServletRequest req) {
        Product p = productRepo.findById(id).orElse(null);
        if (p == null) return "redirect:/";
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) {
            Categories.Category cat = Categories.byId(p.categoryId);
            String kw = cat.keywords() + " " + p.name;
            platform.reportBehavior(new Contracts.BehaviorReport(c.uid2(), p.categoryId, p.categoryName,
                    kw, p.id, p.name, "click"));
            behaviorRepo.save(new BehaviorLog(c.uid2(), p.id, p.categoryId, p.categoryName, kw, "click"));
        }
        return "redirect:/product/" + id;
    }

    /** 加入购物车：权重 +4。未登录时先放进游客购物车，登录后合并进账号。 */
    @PostMapping("/cart/add/{id}")
    public String addCart(@PathVariable Long id, HttpServletRequest req, HttpServletResponse resp, RedirectAttributes ra) {
        Product p = productRepo.findById(id).orElse(null);
        if (p == null) return "redirect:/";
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) {
            Categories.Category cat = Categories.byId(p.categoryId);
            String kw = cat.keywords() + " " + p.name;
            platform.reportBehavior(new Contracts.BehaviorReport(c.uid2(), p.categoryId, p.categoryName,
                    kw, p.id, p.name, "add_cart"));
            behaviorRepo.save(new BehaviorLog(c.uid2(), p.id, p.categoryId, p.categoryName, kw, "add_cart"));
            CartItem existing = cartItemRepo.findByUid2AndProductId(c.uid2(), id);
            if (existing == null) cartItemRepo.save(new CartItem(c.uid2(), id, 1));
            else {
                existing.quantity += 1;
                cartItemRepo.save(existing);
            }
        } else {
            addGuestCart(req, resp, id);
        }
        ra.addFlashAttribute("cartMsg", "已加入购物车");
        return "redirect:/product/" + id;
    }

    @GetMapping("/merchant")
    public String merchant(HttpServletRequest req, HttpServletResponse resp, Model m) {
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        if (u == null || !ssoClient.isSessionValid(SsoInterceptor.tokenValue(req))) {
            SsoInterceptor.redirectToLogin(req, resp, ssoBaseUrl);
            return null;
        }
        Merchant mer = merchantRepo.findBySsoUsername(u.username());
        if (mer == null) {
            m.addAttribute("notMerchant", true);
            return "merchant";
        }
        m.addAttribute("merchant", mer);
        m.addAttribute("categories", Categories.ALL);
        m.addAttribute("ads", platform.listAds(u.username()));
        return "merchant";
    }

    @PostMapping("/merchant/ads/submit")
    public String submitAd(HttpServletRequest req, HttpServletResponse resp,
                           @RequestParam String title, @RequestParam String material, @RequestParam String image,
                           @RequestParam String productName, @RequestParam Long categoryId,
                           @RequestParam double totalBudget, @RequestParam double bidPrice,
                           RedirectAttributes ra) {
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        if (u == null || !ssoClient.isSessionValid(SsoInterceptor.tokenValue(req))) {
            SsoInterceptor.redirectToLogin(req, resp, ssoBaseUrl);
            return null;
        }
        Merchant mer = merchantRepo.findBySsoUsername(u.username());
        if (mer == null) return "redirect:/merchant";
        Categories.Category cat = Categories.byId(categoryId);
        Map<String, Object> result = platform.submitAd(new Contracts.AdSubmit(title, material, image, productName,
                categoryId, cat.name(), totalBudget, bidPrice, u.username()));
        boolean ok = Boolean.TRUE.equals(result.get("ok"));
        ra.addFlashAttribute("submitMsg", ok ? "已提交广告平台审核" : "提交失败：" + result.get("error"));
        return "redirect:/merchant";
    }

    // ---------------- 购物车 ----------------

    @GetMapping("/cart")
    public String cart(HttpServletRequest req, HttpServletResponse resp, Model m) {
        mergeGuestCart(req, resp);
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        boolean loggedIn = c != null;
        List<CartItem> items = new ArrayList<>();
        if (loggedIn) {
            items = cartItemRepo.findByUid2OrderByIdAsc(c.uid2());
        } else {
            for (Long pid : guestCartIds(req)) {
                CartItem ci = new CartItem();
                ci.productId = pid;
                ci.quantity = 1;
                items.add(ci);
            }
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        double total = 0;
        for (CartItem it : items) {
            Product p = productRepo.findById(it.productId).orElse(null);
            if (p == null) continue;
            total += p.price * it.quantity;
            rows.add(Map.of("item", it, "product", p));
        }
        m.addAttribute("rows", rows);
        m.addAttribute("total", total);
        m.addAttribute("loggedIn", loggedIn);
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeCart(@RequestParam Long productId, HttpServletRequest req, HttpServletResponse resp) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) {
            CartItem existing = cartItemRepo.findByUid2AndProductId(c.uid2(), productId);
            if (existing != null) cartItemRepo.delete(existing);
        } else {
            removeGuestCart(req, resp, productId);
        }
        return "redirect:/cart";
    }

    // ---------------- 游客购物车与登录后合并 ----------------

    /** 登录后把未登录期间加入的游客购物车并入账号购物车，然后清除游客 Cookie。 */
    private void mergeGuestCart(HttpServletRequest req, HttpServletResponse resp) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return;
        String raw = cookieValue(req, Contracts.GUEST_CART_COOKIE);
        if (raw == null || raw.isBlank()) return;
        for (String s : raw.split("-")) {
            try {
                Long pid = Long.parseLong(s.trim());
                if (cartItemRepo.findByUid2AndProductId(c.uid2(), pid) == null) {
                    cartItemRepo.save(new CartItem(c.uid2(), pid, 1));
                }
            } catch (Exception ignored) {
            }
        }
        Cookie ck = new Cookie(Contracts.GUEST_CART_COOKIE, "");
        ck.setPath("/");
        ck.setMaxAge(0);
        resp.addCookie(ck);
    }

    private List<Long> guestCartIds(HttpServletRequest req) {
        String raw = cookieValue(req, Contracts.GUEST_CART_COOKIE);
        List<Long> ids = new ArrayList<>();
        if (raw == null || raw.isBlank()) return ids;
        for (String s : raw.split("-")) {
            try {
                ids.add(Long.parseLong(s.trim()));
            } catch (Exception ignored) {
            }
        }
        return ids;
    }

    private void addGuestCart(HttpServletRequest req, HttpServletResponse resp, Long productId) {
        List<Long> ids = guestCartIds(req);
        if (!ids.contains(productId)) ids.add(productId);
        setGuestCart(resp, ids);
    }

    private void removeGuestCart(HttpServletRequest req, HttpServletResponse resp, Long productId) {
        List<Long> ids = guestCartIds(req);
        ids.remove(productId);
        setGuestCart(resp, ids);
    }

    private void setGuestCart(HttpServletResponse resp, List<Long> ids) {
        String v = ids.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining("-"));
        Cookie ck = new Cookie(Contracts.GUEST_CART_COOKIE, v);
        ck.setPath("/");
        ck.setMaxAge(365 * 24 * 3600);
        resp.addCookie(ck);
    }

    private String cookieValue(HttpServletRequest req, String name) {
        Cookie[] cs = req.getCookies();
        if (cs == null) return null;
        for (Cookie c : cs) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}
