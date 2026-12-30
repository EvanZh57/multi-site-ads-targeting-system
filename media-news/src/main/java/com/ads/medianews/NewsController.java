package com.ads.medianews;

import com.ads.common.Contracts;
import com.ads.common.Likes;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.medianews.entities.Article;
import com.ads.medianews.entities.Comment;
import com.ads.medianews.entities.Subscription;
import com.ads.medianews.repos.ArticleRepo;
import com.ads.medianews.repos.CommentRepo;
import com.ads.medianews.repos.SubscriptionRepo;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class NewsController {

    private final ArticleRepo repo;
    private final CommentRepo commentRepo;
    private final SubscriptionRepo subscriptionRepo;
    private final MediaAdClient adClient;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomBaseUrl;

    public NewsController(ArticleRepo repo, CommentRepo commentRepo, SubscriptionRepo subscriptionRepo, MediaAdClient adClient) {
        this.repo = repo;
        this.commentRepo = commentRepo;
        this.subscriptionRepo = subscriptionRepo;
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

        // 每个文章的评论数
        Map<Long, Long> commentCounts = new HashMap<>();
        for (Article a : items) commentCounts.put(a.id, commentRepo.countByItemId(a.id));
        m.addAttribute("commentCounts", commentCounts);

        // 订阅状态
        m.addAttribute("subscriberCount", subscriptionRepo.count());
        m.addAttribute("subscribed", c != null && subscriptionRepo.existsByUid2(c.uid2()));

        // 右侧栏热门榜：按点赞数降序取前 6
        m.addAttribute("hotArticles", repo.findAll().stream()
                .sorted((a, b) -> Long.compare(b.likes, a.likes))
                .limit(6).toList());

        // 分类快览：各分类文章数（保持出现顺序）
        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (Article a : repo.findAll()) categoryCounts.merge(a.category, 1L, Long::sum);
        m.addAttribute("categoryCounts", categoryCounts);
        return "index";
    }

    /** 文章详情页：完整内容、配图放大与评论。 */
    @GetMapping("/article/{id}")
    public String article(@PathVariable Long id, HttpServletRequest req, Model m) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        Article a = repo.findById(id).orElse(null);
        if (a == null) return "redirect:/";
        m.addAttribute("a", a);
        m.addAttribute("liked", c != null && Likes.contains(a.likedUids, c.uid2()));
        m.addAttribute("commentCount", commentRepo.countByItemId(id));
        return "article";
    }

    @GetMapping("/ad/click")
    public String adClick(@RequestParam Long adId, @RequestParam Long slotId, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) adClient.track("click", adId, slotId, c.uid2());
        return "redirect:" + ecomBaseUrl + "/";
    }

    /** 点赞 / 取消点赞（AJAX，不刷新页面）。未登录返回 login=true。 */
    @PostMapping("/api/items/{id}/like")
    @ResponseBody
    public Map<String, Object> like(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        Article a = repo.findById(id).orElse(null);
        if (a == null) return Map.of("ok", false);
        Set<String> liked = Likes.parse(a.likedUids);
        boolean nowLiked;
        if (liked.contains(c.uid2())) {
            liked.remove(c.uid2());
            a.likes = Math.max(0, a.likes - 1);
            nowLiked = false;
        } else {
            liked.add(c.uid2());
            a.likes++;
            nowLiked = true;
        }
        a.likedUids = Likes.join(liked);
        repo.save(a);
        return Map.of("ok", true, "liked", nowLiked, "likes", a.likes);
    }

    /** 转发（AJAX，不刷新页面）。未登录返回 login=true。 */
    @PostMapping("/api/items/{id}/repost")
    @ResponseBody
    public Map<String, Object> repost(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        Article a = repo.findById(id).orElse(null);
        if (a == null) return Map.of("ok", false);
        a.reposts++;
        repo.save(a);
        return Map.of("ok", true, "reposts", a.reposts);
    }

    /** 发布评论（AJAX）。未登录返回 login=true。 */
    @PostMapping("/api/items/{id}/comment")
    @ResponseBody
    public Map<String, Object> comment(@PathVariable Long id, @RequestParam String content, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        if (content == null || content.isBlank()) return Map.of("ok", false, "error", "评论内容不能为空");
        String author = (c.label() == null || c.label().isBlank()) ? "匿名用户" : c.label();
        commentRepo.save(new Comment(id, author, content.trim()));
        return Map.of("ok", true, "count", commentRepo.countByItemId(id));
    }

    /** 评论列表（AJAX）。 */
    @GetMapping("/api/items/{id}/comments")
    @ResponseBody
    public List<Map<String, Object>> comments(@PathVariable Long id) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Comment cm : commentRepo.findByItemIdOrderByIdDesc(id)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("author", cm.author);
            row.put("content", cm.content);
            row.put("time", cm.time);
            out.add(row);
        }
        return out;
    }

    /** 订阅 / 取消订阅每日早报（AJAX）。未登录返回 login=true。 */
    @PostMapping("/api/subscribe")
    @ResponseBody
    public Map<String, Object> subscribe(@RequestParam(required = false) String email, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        if (subscriptionRepo.existsByUid2(c.uid2())) {
            subscriptionRepo.deleteByUid2(c.uid2());
            return Map.of("ok", true, "subscribed", false, "count", subscriptionRepo.count());
        }
        subscriptionRepo.save(new Subscription(c.uid2(), norm(email)));
        return Map.of("ok", true, "subscribed", true, "count", subscriptionRepo.count());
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
            item.put("reposts", a.reposts);
            out.add(item);
        }
        return out;
    }

    /** 空白字符串归一化为 null，供模板判断「未选择」使用。 */
    private static String norm(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
