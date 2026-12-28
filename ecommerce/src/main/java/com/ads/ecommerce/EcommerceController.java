package com.ads.ecommerce;

import com.ads.common.Categories;
import com.ads.common.Contracts;
import com.ads.common.CurrentUser;
import com.ads.common.SsoInterceptor;
import com.ads.ecommerce.entities.BehaviorLog;
import com.ads.ecommerce.entities.Merchant;
import com.ads.ecommerce.entities.Product;
import com.ads.ecommerce.repos.BehaviorLogRepo;
import com.ads.ecommerce.repos.MerchantRepo;
import com.ads.ecommerce.repos.ProductRepo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class EcommerceController {

    private final ProductRepo productRepo;
    private final MerchantRepo merchantRepo;
    private final BehaviorLogRepo behaviorRepo;
    private final PlatformClient platform;

    public EcommerceController(ProductRepo productRepo, MerchantRepo merchantRepo,
                               BehaviorLogRepo behaviorRepo, PlatformClient platform) {
        this.productRepo = productRepo;
        this.merchantRepo = merchantRepo;
        this.behaviorRepo = behaviorRepo;
        this.platform = platform;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) String q, Model m) {
        List<Product> products;
        if (categoryId != null) products = productRepo.findByCategoryId(categoryId);
        else if (q != null && !q.isBlank()) products = productRepo.findByNameContainingIgnoreCase(q.trim());
        else products = productRepo.findAll();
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
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        if (u != null) {
            Categories.Category cat = Categories.byId(p.categoryId);
            String kw = cat.keywords() + " " + p.name;
            // 实时上报浏览行为到广告平台（精准推荐的数据来源）
            platform.reportBehavior(new Contracts.BehaviorReport(u.id(), p.categoryId, p.categoryName,
                    kw, p.id, p.name, "view"));
            behaviorRepo.save(new BehaviorLog(u.id(), p.id, p.categoryId, p.categoryName, kw, "view"));
        }
        m.addAttribute("p", p);
        return "product";
    }

    @GetMapping("/merchant")
    public String merchant(HttpServletRequest req, Model m) {
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        Merchant mer = (u == null) ? null : merchantRepo.findBySsoUsername(u.username());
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
    public String submitAd(HttpServletRequest req,
                           @RequestParam String title, @RequestParam String material, @RequestParam String image,
                           @RequestParam String productName, @RequestParam Long categoryId,
                           @RequestParam double totalBudget, @RequestParam double bidPrice,
                           RedirectAttributes ra) {
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        Merchant mer = (u == null) ? null : merchantRepo.findBySsoUsername(u.username());
        if (mer == null) return "redirect:/merchant";
        Categories.Category cat = Categories.byId(categoryId);
        Map<String, Object> resp = platform.submitAd(new Contracts.AdSubmit(title, material, image, productName,
                categoryId, cat.name(), totalBudget, bidPrice, u.username()));
        boolean ok = Boolean.TRUE.equals(resp.get("ok"));
        ra.addFlashAttribute("submitMsg", ok ? "✅ 已提交广告平台审核" : "❌ 提交失败：" + resp.get("error"));
        return "redirect:/merchant";
    }
}
