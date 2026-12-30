package com.ads.mediaweibo;

import com.ads.common.Contracts;
import com.ads.common.Likes;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.mediaweibo.entities.Comment;
import com.ads.mediaweibo.entities.Post;
import com.ads.mediaweibo.repos.CommentRepo;
import com.ads.mediaweibo.repos.PostRepo;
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
public class WeiboController {

    private final PostRepo repo;
    private final CommentRepo commentRepo;
    private final MediaAdClient adClient;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomBaseUrl;

    public WeiboController(PostRepo repo, CommentRepo commentRepo, MediaAdClient adClient) {
        this.repo = repo;
        this.commentRepo = commentRepo;
        this.adClient = adClient;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String tab,
                       @RequestParam(required = false) String q,
                       HttpServletRequest req, Model m) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        List<Post> items = repo.findAll();
        if (q != null && !q.isBlank()) {
            String kw = q.trim().toLowerCase();
            items = items.stream()
                    .filter(p -> (p.text + " " + p.author).toLowerCase().contains(kw))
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
            for (Post p : items) if (Likes.contains(p.likedUids, c.uid2())) likedIds.add(p.id);
        }
        m.addAttribute("likedIds", likedIds);

        Map<Long, Long> commentCounts = new HashMap<>();
        for (Post p : items) commentCounts.put(p.id, commentRepo.countByItemId(p.id));
        m.addAttribute("commentCounts", commentCounts);
        return "index";
    }

    @GetMapping("/ad/click")
    public String adClick(@RequestParam Long adId, @RequestParam Long slotId, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) adClient.track("click", adId, slotId, c.uid2());
        return "redirect:" + ecomBaseUrl + "/";
    }

    /** 点赞 / 取消点赞（AJAX）。 */
    @PostMapping("/api/items/{id}/like")
    @ResponseBody
    public Map<String, Object> like(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        Post p = repo.findById(id).orElse(null);
        if (p == null) return Map.of("ok", false);
        Set<String> liked = Likes.parse(p.likedUids);
        boolean nowLiked;
        if (liked.contains(c.uid2())) {
            liked.remove(c.uid2());
            p.likes = Math.max(0, p.likes - 1);
            nowLiked = false;
        } else {
            liked.add(c.uid2());
            p.likes++;
            nowLiked = true;
        }
        p.likedUids = Likes.join(liked);
        repo.save(p);
        return Map.of("ok", true, "liked", nowLiked, "likes", p.likes);
    }

    /** 转发（AJAX）。 */
    @PostMapping("/api/items/{id}/repost")
    @ResponseBody
    public Map<String, Object> repost(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        Post p = repo.findById(id).orElse(null);
        if (p == null) return Map.of("ok", false);
        p.reposts++;
        repo.save(p);
        return Map.of("ok", true, "reposts", p.reposts);
    }

    /** 发布评论（AJAX）。 */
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

    /** 媒体站内容接口：返回微博列表的 JSON。 */
    @GetMapping("/api/items")
    @ResponseBody
    public List<Map<String, Object>> apiItems() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Post p : repo.findAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.id);
            item.put("author", p.author);
            item.put("avatar", p.avatar);
            item.put("text", p.text);
            item.put("image", p.image);
            item.put("likes", p.likes);
            item.put("reposts", p.reposts);
            item.put("time", p.time);
            out.add(item);
        }
        return out;
    }
}
