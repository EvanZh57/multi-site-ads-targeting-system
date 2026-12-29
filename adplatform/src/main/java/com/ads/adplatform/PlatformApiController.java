package com.ads.adplatform;

import com.ads.adplatform.entities.Ad;
import com.ads.adplatform.entities.Click;
import com.ads.adplatform.entities.Impression;
import com.ads.adplatform.entities.Interest;
import com.ads.adplatform.entities.Member;
import com.ads.adplatform.entities.Slot;
import com.ads.adplatform.repos.AdRepo;
import com.ads.adplatform.repos.ClickRepo;
import com.ads.adplatform.repos.ImpressionRepo;
import com.ads.adplatform.repos.InterestRepo;
import com.ads.adplatform.repos.MemberRepo;
import com.ads.adplatform.repos.SlotRepo;
import com.ads.common.Contracts;
import com.ads.common.Time;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** 面向电商/媒体站点的跨站服务接口，用会员密钥（X-Api-Key）鉴权。 */
@RestController
@RequestMapping("/api")
public class PlatformApiController {

    private final MemberRepo memberRepo;
    private final AdRepo adRepo;
    private final InterestRepo interestRepo;
    private final SlotRepo slotRepo;
    private final ImpressionRepo impressionRepo;
    private final ClickRepo clickRepo;

    public PlatformApiController(MemberRepo memberRepo, AdRepo adRepo, InterestRepo interestRepo,
                                 SlotRepo slotRepo, ImpressionRepo impressionRepo, ClickRepo clickRepo) {
        this.memberRepo = memberRepo;
        this.adRepo = adRepo;
        this.interestRepo = interestRepo;
        this.slotRepo = slotRepo;
        this.impressionRepo = impressionRepo;
        this.clickRepo = clickRepo;
    }

    private Member auth(String apiKey) {
        if (apiKey == null) return null;
        Member m = memberRepo.findByApiKey(apiKey);
        return (m != null && m.approved) ? m : null;
    }

    private Map<String, Object> err(String msg) {
        return Map.of("ok", false, "error", msg);
    }

    // ---------- 电商 → 平台：上报用户浏览行为（精准推荐的数据来源） ----------

    @PostMapping("/behavior")
    public Map<String, Object> behavior(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                        @RequestBody Contracts.BehaviorReport r) {
        Member m = auth(apiKey);
        if (m == null || !Contracts.MEMBER_ECOMMERCE.equals(m.type)) return err("无效会员密钥");
        int delta = switch (r.eventType() == null ? "view" : r.eventType()) {
            case "add_cart" -> 4;
            case "click" -> 3;
            case "search" -> 2;
            default -> 1;
        };
        Interest it = interestRepo.findByUid2AndCategoryId(r.uid2(), r.categoryId());
        if (it == null) {
            it = new Interest(r.uid2(), r.categoryId(), r.categoryName());
            it = interestRepo.save(it);
        }
        it.weight += delta;
        it.categoryName = r.categoryName();
        String kw = r.keywords() == null ? "" : r.keywords();
        if (!kw.isBlank()) {
            String base = (it.keywords == null || it.keywords.isBlank()) ? kw : it.keywords + " " + kw;
            it.keywords = capKeywords(base);
        }
        it.updatedAt = Time.now();
        interestRepo.save(it);
        return Map.of("ok", true, "uid2", r.uid2(), "categoryId", r.categoryId(), "weight", it.weight);
    }

    // ---------- 电商 → 平台：提交广告审核 ----------

    @PostMapping("/advertiser/ads")
    public Map<String, Object> submitAd(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                        @RequestBody Contracts.AdSubmit s) {
        Member m = auth(apiKey);
        if (m == null || !Contracts.MEMBER_ECOMMERCE.equals(m.type)) return err("无效会员密钥");
        Ad ad = new Ad(m.id, s.advertiserUsername(), s.productName(), s.title(), s.material(), s.image(),
                s.categoryId(), s.categoryName(), s.totalBudget(), s.bidPrice());
        adRepo.save(ad);
        return Map.of("ok", true, "adId", ad.id, "status", ad.status);
    }

    // ---------- 电商/投放商 → 平台：查询广告状态与数据 ----------

    @GetMapping("/advertiser/ads")
    public List<Map<String, Object>> advertiserAds(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                                   @RequestParam(required = false) String username) {
        Member m = auth(apiKey);
        if (m == null) return List.of();
        List<Ad> ads = (username != null && !username.isBlank())
                ? adRepo.findByAdvertiserUsernameOrderByIdDesc(username)
                : adRepo.findByMemberIdOrderByIdDesc(m.id);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Ad a : ads) out.add(adView(a));
        return out;
    }

    // ---------- 媒体 → 平台：带用户标识请求广告（精准匹配） ----------

    @GetMapping("/ad")
    public Contracts.AdServe serveAd(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                     @RequestParam String uid2,
                                     @RequestParam Long slotId) {
        Member m = auth(apiKey);
        if (m == null || !Contracts.MEMBER_MEDIA.equals(m.type)) return new Contracts.AdServe(null, null, null, null, null, null, null, 0);
        Slot slot = slotRepo.findById(slotId).orElse(null);
        if (slot == null || !slot.memberId.equals(m.id)) return new Contracts.AdServe(null, null, null, null, null, null, null, 0);

        List<Ad> candidates = adRepo.findAll().stream()
                .filter(a -> Contracts.AD_APPROVED.equals(a.status) && !a.paused && a.remainingBudget > 0)
                .toList();
        if (candidates.isEmpty()) return new Contracts.AdServe(null, null, null, null, null, null, null, 0);

        Map<Long, Long> weightByCat = new HashMap<>();
        List<String> userKeywords = new ArrayList<>();
        for (Interest it : interestRepo.findByUid2OrderByWeightDesc(uid2)) {
            weightByCat.put(it.categoryId, it.weight);
            if (it.keywords != null) {
                for (String k : it.keywords.split("\\s+")) if (!k.isBlank()) userKeywords.add(k);
            }
        }

        Ad best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Ad a : candidates) {
            long w = weightByCat.getOrDefault(a.categoryId, 0L);
            double score = 10.0 * w + keywordHits(a, userKeywords) + Math.log1p(a.bidPrice);
            if (score > bestScore) {
                bestScore = score;
                best = a;
            }
        }
        if (best == null) return new Contracts.AdServe(null, null, null, null, null, null, null, 0);
        return new Contracts.AdServe(best.id, best.title, best.material, best.image, best.productName,
                best.categoryName, slot.id, best.bidPrice);
    }

    // ---------- 媒体 → 平台：上报曝光/点击（结算） ----------

    @PostMapping("/track")
    public Map<String, Object> track(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                     @RequestBody Contracts.Track t) {
        Member m = auth(apiKey);
        if (m == null || !Contracts.MEMBER_MEDIA.equals(m.type)) return err("无效会员密钥");
        Ad ad = adRepo.findById(t.adId()).orElse(null);
        Slot slot = slotRepo.findById(t.slotId()).orElse(null);
        if (ad == null || slot == null) return err("广告或广告位不存在");
        double price;
        if ("click".equals(t.type())) {
            price = slot.pricePerClick;
            ad.clicks++;
            slot.clicks++;
            clickRepo.save(new Click(ad.id, slot.id, t.uid2(), m.id));
        } else {
            price = slot.pricePerImpression;
            ad.impressions++;
            slot.impressions++;
            impressionRepo.save(new Impression(ad.id, slot.id, t.uid2(), m.id));
        }
        ad.cost += price;
        slot.revenue += price;
        ad.remainingBudget = ad.totalBudget - ad.cost;
        adRepo.save(ad);
        slotRepo.save(slot);
        return Map.of("ok", true, "adId", ad.id, "cost", ad.cost, "remainingBudget", ad.remainingBudget);
    }

    // ---------- 媒体 → 平台：注册/查询广告位 ----------

    @PostMapping("/slots")
    public Map<String, Object> registerSlot(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey,
                                            @RequestBody Map<String, Object> body) {
        Member m = auth(apiKey);
        if (m == null || !Contracts.MEMBER_MEDIA.equals(m.type)) return err("无效会员密钥");
        Slot s = new Slot(m.id, m.name, str(body, "name"), str(body, "position"), str(body, "size"),
                dbl(body, "pricePerImpression"), dbl(body, "pricePerClick"));
        slotRepo.save(s);
        return Map.of("ok", true, "slotId", s.id);
    }

    @GetMapping("/slots")
    public List<Map<String, Object>> slots(@RequestHeader(value = Contracts.API_KEY_HEADER, required = false) String apiKey) {
        Member m = auth(apiKey);
        if (m == null) return List.of();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Slot s : slotRepo.findByMemberIdOrderByIdAsc(m.id)) out.add(slotView(s));
        return out;
    }

    // ---------- helpers ----------

    private Map<String, Object> adView(Ad a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("adId", a.id);
        m.put("productName", a.productName);
        m.put("title", a.title);
        m.put("material", a.material);
        m.put("image", a.image);
        m.put("categoryName", a.categoryName);
        m.put("totalBudget", a.totalBudget);
        m.put("remainingBudget", a.remainingBudget);
        m.put("bidPrice", a.bidPrice);
        m.put("status", a.status);
        m.put("paused", a.paused);
        m.put("reviewComment", a.reviewComment);
        m.put("impressions", a.impressions);
        m.put("clicks", a.clicks);
        m.put("cost", a.cost);
        m.put("createdAt", a.createdAt);
        return m;
    }

    private Map<String, Object> slotView(Slot s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("slotId", s.id);
        m.put("name", s.name);
        m.put("position", s.position);
        m.put("size", s.size);
        m.put("pricePerImpression", s.pricePerImpression);
        m.put("pricePerClick", s.pricePerClick);
        m.put("impressions", s.impressions);
        m.put("clicks", s.clicks);
        m.put("revenue", s.revenue);
        m.put("createdAt", s.createdAt);
        return m;
    }

    private double keywordHits(Ad a, List<String> userKeywords) {
        String text = (a.title + " " + a.material + " " + a.productName + " " + a.categoryName).toLowerCase();
        double hits = 0;
        for (String k : userKeywords) {
            if (!k.isBlank() && text.contains(k.toLowerCase())) hits += 1.0;
        }
        return hits;
    }

    private String capKeywords(String s) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String k : s.split("\\s+")) if (!k.isBlank()) set.add(k);
        List<String> list = new ArrayList<>(set);
        if (list.size() > 20) list = list.subList(list.size() - 20, list.size());
        return String.join(" ", list);
    }

    private String str(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v == null ? "" : String.valueOf(v);
    }

    private double dbl(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v instanceof Number ? ((Number) v).doubleValue() : 0.0;
    }
}
