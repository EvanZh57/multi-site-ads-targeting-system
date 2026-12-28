package com.ads.adplatform;

import com.ads.adplatform.entities.Ad;
import com.ads.adplatform.entities.Interest;
import com.ads.adplatform.entities.Member;
import com.ads.adplatform.entities.Operator;
import com.ads.adplatform.entities.Slot;
import com.ads.adplatform.repos.AdRepo;
import com.ads.adplatform.repos.InterestRepo;
import com.ads.adplatform.repos.MemberRepo;
import com.ads.adplatform.repos.OperatorRepo;
import com.ads.adplatform.repos.SlotRepo;
import com.ads.common.Categories;
import com.ads.common.Contracts;
import com.ads.common.CurrentUser;
import com.ads.common.SsoInterceptor;
import com.ads.common.Time;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PlatformController {

    private final OperatorRepo operatorRepo;
    private final MemberRepo memberRepo;
    private final AdRepo adRepo;
    private final InterestRepo interestRepo;
    private final SlotRepo slotRepo;

    public PlatformController(OperatorRepo operatorRepo, MemberRepo memberRepo, AdRepo adRepo,
                              InterestRepo interestRepo, SlotRepo slotRepo) {
        this.operatorRepo = operatorRepo;
        this.memberRepo = memberRepo;
        this.adRepo = adRepo;
        this.interestRepo = interestRepo;
        this.slotRepo = slotRepo;
    }

    private Operator operator(HttpServletRequest req) {
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        if (u == null) return null;
        return operatorRepo.findBySsoUsername(u.username());
    }

    private Operator require(HttpServletRequest req, String role) {
        Operator op = operator(req);
        return (op != null && role.equals(op.role)) ? op : null;
    }

    @GetMapping("/")
    public String index(HttpServletRequest req) {
        Operator op = operator(req);
        if (op == null) return "no-access";
        return switch (op.role) {
            case Contracts.ROLE_ADMIN -> "redirect:/admin";
            case Contracts.ROLE_ADVERTISER -> "redirect:/advertiser";
            default -> "redirect:/slot";
        };
    }

    // ---------------- 系统管理员 ----------------

    @GetMapping("/admin")
    public String admin(HttpServletRequest req, Model m) {
        Operator op = require(req, Contracts.ROLE_ADMIN);
        if (op == null) return "no-access";
        m.addAttribute("op", op);
        m.addAttribute("members", memberRepo.findAll());
        m.addAttribute("pendingAds", adRepo.findByStatus(Contracts.AD_PENDING));
        m.addAttribute("allAds", adRepo.findAll());
        m.addAttribute("interests", interestRepo.findAll());
        m.addAttribute("categories", Categories.ALL);
        m.addAttribute("totalSpend", adRepo.findAll().stream().mapToDouble(a -> a.cost).sum());
        m.addAttribute("totalRevenue", slotRepo.findAll().stream().mapToDouble(s -> s.revenue).sum());
        return "admin";
    }

    @PostMapping("/admin/members/approve")
    public String approveMember(@RequestParam Long memberId) {
        memberRepo.findById(memberId).ifPresent(mm -> {
            mm.approved = true;
            memberRepo.save(mm);
        });
        return "redirect:/admin";
    }

    @PostMapping("/admin/ads/review")
    public String reviewAd(@RequestParam Long adId, @RequestParam boolean approve,
                           @RequestParam(required = false) String comment) {
        adRepo.findById(adId).ifPresent(a -> {
            a.status = approve ? Contracts.AD_APPROVED : Contracts.AD_REJECTED;
            a.reviewComment = comment == null ? "" : comment;
            adRepo.save(a);
        });
        return "redirect:/admin";
    }

    @PostMapping("/admin/interests/update")
    public String updateInterest(@RequestParam Long userId, @RequestParam Long categoryId, @RequestParam long weight) {
        Interest it = interestRepo.findByUserIdAndCategoryId(userId, categoryId);
        if (it == null) {
            it = new Interest(userId, categoryId, Categories.name(categoryId));
            it = interestRepo.save(it);
        }
        it.weight = weight;
        it.updatedAt = Time.now();
        interestRepo.save(it);
        return "redirect:/admin";
    }

    // ---------------- 广告投放商 ----------------

    @GetMapping("/advertiser")
    public String advertiser(HttpServletRequest req, Model m) {
        Operator op = require(req, Contracts.ROLE_ADVERTISER);
        if (op == null) return "no-access";
        m.addAttribute("op", op);
        m.addAttribute("ads", adRepo.findByAdvertiserUsernameOrderByIdDesc(op.ssoUsername));
        m.addAttribute("categories", Categories.ALL);
        return "advertiser";
    }

    @PostMapping("/advertiser/ads/new")
    public String newAd(HttpServletRequest req,
                        @RequestParam String title, @RequestParam String material, @RequestParam String image,
                        @RequestParam String productName, @RequestParam Long categoryId,
                        @RequestParam double totalBudget, @RequestParam double bidPrice) {
        Operator op = require(req, Contracts.ROLE_ADVERTISER);
        if (op == null) return "no-access";
        Categories.Category cat = Categories.byId(categoryId);
        adRepo.save(new Ad(op.memberId, op.ssoUsername, productName, title, material, image,
                categoryId, cat.name(), totalBudget, bidPrice));
        return "redirect:/advertiser";
    }

    @PostMapping("/advertiser/ads/pause")
    public String pauseAd(@RequestParam Long adId) {
        adRepo.findById(adId).ifPresent(a -> {
            a.paused = true;
            adRepo.save(a);
        });
        return "redirect:/advertiser";
    }

    @PostMapping("/advertiser/ads/resume")
    public String resumeAd(@RequestParam Long adId) {
        adRepo.findById(adId).ifPresent(a -> {
            a.paused = false;
            adRepo.save(a);
        });
        return "redirect:/advertiser";
    }

    // ---------------- 广告位提供者 ----------------

    @GetMapping("/slot")
    public String slot(HttpServletRequest req, Model m) {
        Operator op = require(req, Contracts.ROLE_SLOT_PROVIDER);
        if (op == null) return "no-access";
        m.addAttribute("op", op);
        m.addAttribute("slots", slotRepo.findByMemberIdOrderByIdAsc(op.memberId));
        return "slot";
    }

    @PostMapping("/slot/new")
    public String newSlot(HttpServletRequest req,
                          @RequestParam String name, @RequestParam String position, @RequestParam String size,
                          @RequestParam double pricePerImpression, @RequestParam double pricePerClick) {
        Operator op = require(req, Contracts.ROLE_SLOT_PROVIDER);
        if (op == null) return "no-access";
        Member mem = memberRepo.findById(op.memberId).orElse(null);
        String memName = mem == null ? "" : mem.name;
        slotRepo.save(new Slot(op.memberId, memName, name, position, size, pricePerImpression, pricePerClick));
        return "redirect:/slot";
    }
}
