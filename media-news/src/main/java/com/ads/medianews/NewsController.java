package com.ads.medianews;

import com.ads.common.Contracts;
import com.ads.common.Likes;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.medianews.entities.Article;
import com.ads.medianews.repos.ArticleRepo;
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
public class NewsController {

    private final ArticleRepo repo;
    private final MediaAdClient adClient;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomBaseUrl;

    public NewsController(ArticleRepo repo, MediaAdClient adClient) {
        this.repo = repo;
        this.adClient = adClient;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String cat,
                       @RequestParam(required = false) String q,
                       HttpServletRequest req, Model m) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        List<Article> items = repo.findAll();
        if (q != null && !q.isBlank()) {
            String kw = q.trim().toLowerCase();
            items = items.stream()
                    .filter(a -> (a.title + " " + a.body + " " + a.author + " " + a.category).toLowerCase().contains(kw))
                    .toList();
        }
        // 大类过滤
        if (cat != null && !cat.isBlank()) {
            items = items.stream().filter(a -> cat.equals(a.category)).toList();
        }
        m.addAttribute("items", items);
        // 空白值归一化为 null，保证模板里「当前标签高亮」判断正确（空字符串会被视为未选择）
        m.addAttribute("cat", norm(cat));
        m.addAttribute("q", norm(q));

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
            for (Article a : items) if (Likes.contains(a.likedUids, c.uid2())) likedIds.add(a.id);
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

    /** 点赞/取消点赞（表单提交后回到首页，页面刷新即可看到新数量与「已赞」状态）。 */
    @PostMapping("/items/{id}/like")
    public String like(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return "redirect:/login?redirect=/";
        toggleLike(id, c.uid2());
        return "redirect:/";
    }

    /** 媒体站内容接口：返回文章列表的 JSON。 */
    @GetMapping("/api/items")
    @ResponseBody
    public List<Map<String, Object>> apiItems() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Article a : repo.findAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", a.id);
            item.put("title", a.title);
            item.put("body", a.body);
            item.put("category", a.category);
            item.put("author", a.author);
            item.put("time", a.time);
            item.put("likes", a.likes);
            out.add(item);
        }
        return out;
    }

    /** 空白字符串归一化为 null，供模板判断「未选择」使用。 */
    private static String norm(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private void toggleLike(Long id, String uid2) {
        Article a = repo.findById(id).orElse(null);
        if (a == null) return;
        Set<String> liked = Likes.parse(a.likedUids);
        if (liked.contains(uid2)) {
            liked.remove(uid2);
            a.likes = Math.max(0, a.likes - 1);
        } else {
            liked.add(uid2);
            a.likes++;
        }
        a.likedUids = Likes.join(liked);
        repo.save(a);
    }
}
