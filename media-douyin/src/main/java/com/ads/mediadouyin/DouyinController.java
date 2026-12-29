package com.ads.mediadouyin;

import com.ads.common.Contracts;
import com.ads.common.Likes;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.mediadouyin.entities.Video;
import com.ads.mediadouyin.repos.VideoRepo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class DouyinController {

    private final VideoRepo repo;
    private final MediaAdClient adClient;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomBaseUrl;

    public DouyinController(VideoRepo repo, MediaAdClient adClient) {
        this.repo = repo;
        this.adClient = adClient;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String tab,
                       @RequestParam(required = false) String q,
                       HttpServletRequest req, Model m) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        List<Video> items = repo.findAll();
        if (q != null && !q.isBlank()) {
            String kw = q.trim().toLowerCase();
            items = items.stream()
                    .filter(v -> (v.title + " " + v.author).toLowerCase().contains(kw))
                    .toList();
        }
        if ("hot".equals(tab)) {
            items = items.stream().sorted((a, b) -> Long.compare(b.likes, a.likes)).toList();
        }
        m.addAttribute("items", items);
        m.addAttribute("tab", tab);
        m.addAttribute("q", q);

        List<Contracts.AdServe> ads = List.of();
        if (c != null) {
            ads = adClient.requestAds(c.uid2());
            for (Contracts.AdServe a : ads) {
                if (a != null && a.adId() != null) adClient.track("impression", a.adId(), a.slotId(), c.uid2());
            }
        }
        m.addAttribute("ad1", ads.size() > 0 ? ads.get(0) : null);
        m.addAttribute("ad2", ads.size() > 1 ? ads.get(1) : null);

        Set<Long> likedIds = new HashSet<>();
        if (c != null) {
            for (Video v : items) if (Likes.contains(v.likedUids, c.uid2())) likedIds.add(v.id);
        }
        m.addAttribute("likedIds", likedIds);
        return "index";
    }

    @GetMapping("/ad/click")
    public String adClick(@RequestParam Long adId, @RequestParam Long slotId, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) adClient.track("click", adId, slotId, c.uid2());
        return "redirect:" + ecomBaseUrl + "/";
    }

    @PostMapping("/items/{id}/like")
    public String like(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return "redirect:/login?redirect=/";
        toggleLike(id, c.uid2());
        return "redirect:/";
    }

    /** 媒体站内容接口：返回视频列表的 JSON。 */
    @GetMapping("/api/items")
    @ResponseBody
    public List<Map<String, Object>> apiItems() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Video v : repo.findAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", v.id);
            item.put("title", v.title);
            item.put("author", v.author);
            item.put("cover", v.cover);
            item.put("likes", v.likes);
            item.put("time", v.time);
            out.add(item);
        }
        return out;
    }

    private void toggleLike(Long id, String uid2) {
        Video v = repo.findById(id).orElse(null);
        if (v == null) return;
        Set<String> liked = Likes.parse(v.likedUids);
        if (liked.contains(uid2)) {
            liked.remove(uid2);
            v.likes = Math.max(0, v.likes - 1);
        } else {
            liked.add(uid2);
            v.likes++;
        }
        v.likedUids = Likes.join(liked);
        repo.save(v);
    }
}
