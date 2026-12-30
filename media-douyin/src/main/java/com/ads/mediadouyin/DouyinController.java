package com.ads.mediadouyin;

import com.ads.common.Contracts;
import com.ads.common.Likes;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.mediadouyin.entities.Comment;
import com.ads.mediadouyin.entities.Video;
import com.ads.mediadouyin.repos.CommentRepo;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class DouyinController {

    private final VideoRepo repo;
    private final CommentRepo commentRepo;
    private final MediaAdClient adClient;

    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomBaseUrl;

    public DouyinController(VideoRepo repo, CommentRepo commentRepo, MediaAdClient adClient) {
        this.repo = repo;
        this.commentRepo = commentRepo;
        this.adClient = adClient;
    }

    /** 视频分区列表（分区名到图标），供侧边栏展示。 */
    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("美食", "🍜");
        CATEGORIES.put("健身", "💪");
        CATEGORIES.put("穿搭", "🧥");
        CATEGORIES.put("美妆", "💄");
        CATEGORIES.put("户外", "⛺");
        CATEGORIES.put("数码", "📱");
        CATEGORIES.put("影像", "🎬");
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String tab,
                       @RequestParam(required = false) String cat,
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
        if (cat != null && !cat.isBlank()) {
            items = items.stream().filter(v -> cat.equals(v.category)).toList();
        }
        if ("hot".equals(tab)) {
            items = items.stream().sorted((a, b) -> Long.compare(b.likes, a.likes)).toList();
        }
        m.addAttribute("items", items);
        m.addAttribute("tab", tab);
        m.addAttribute("cat", norm(cat));
        m.addAttribute("categories", CATEGORIES);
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

        Map<Long, Long> commentCounts = new HashMap<>();
        for (Video v : items) commentCounts.put(v.id, commentRepo.countByItemId(v.id));
        m.addAttribute("commentCounts", commentCounts);

        // 右侧栏热门视频榜：按点赞数降序取前 6
        m.addAttribute("hotVideos", repo.findAll().stream()
                .sorted((a, b) -> Long.compare(b.likes, a.likes))
                .limit(6).toList());

        // 推荐创作者：按作者获赞总数排序前 5
        Map<String, Long> authorLikes = new HashMap<>();
        for (Video v : repo.findAll()) authorLikes.merge(v.author, v.likes, Long::sum);
        List<Map<String, Object>> topAuthors = new ArrayList<>();
        authorLikes.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(5)
                .forEach(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("author", e.getKey());
                    row.put("likes", e.getValue());
                    topAuthors.add(row);
                });
        m.addAttribute("topAuthors", topAuthors);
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
        Video v = repo.findById(id).orElse(null);
        if (v == null) return Map.of("ok", false);
        Set<String> liked = Likes.parse(v.likedUids);
        boolean nowLiked;
        if (liked.contains(c.uid2())) {
            liked.remove(c.uid2());
            v.likes = Math.max(0, v.likes - 1);
            nowLiked = false;
        } else {
            liked.add(c.uid2());
            v.likes++;
            nowLiked = true;
        }
        v.likedUids = Likes.join(liked);
        repo.save(v);
        return Map.of("ok", true, "liked", nowLiked, "likes", v.likes);
    }

    /** 转发（AJAX）。 */
    @PostMapping("/api/items/{id}/repost")
    @ResponseBody
    public Map<String, Object> repost(@PathVariable Long id, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        Video v = repo.findById(id).orElse(null);
        if (v == null) return Map.of("ok", false);
        v.reposts++;
        repo.save(v);
        return Map.of("ok", true, "reposts", v.reposts);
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
            item.put("reposts", v.reposts);
            item.put("time", v.time);
            out.add(item);
        }
        return out;
    }

    /** 空白字符串归一化为 null，供模板判断「未选择」使用。 */
    private static String norm(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
