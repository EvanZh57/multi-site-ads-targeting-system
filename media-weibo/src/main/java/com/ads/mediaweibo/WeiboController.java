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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
                       @RequestParam(required = false) String tag,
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
        if (tag != null && !tag.isBlank()) {
            String t = tag.trim();
            items = items.stream().filter(p -> p.text.contains("#" + t)).toList();
        }
        if ("hot".equals(tab)) {
            items = items.stream().sorted((a, b) -> Long.compare(b.likes, a.likes)).toList();
        }
        m.addAttribute("items", items);
        m.addAttribute("tab", tab);
        m.addAttribute("tag", norm(tag));
        m.addAttribute("q", norm(q));

        // 动态热搜榜：按话题相关微博的总点赞数排序
        m.addAttribute("hotTopics", buildHotTopics(repo.findAll()));

        // 推荐关注：按作者获赞总数排序前 5
        Map<String, Long> authorLikes = new HashMap<>();
        Map<String, String> authorAvatar = new HashMap<>();
        for (Post p : repo.findAll()) {
            authorLikes.merge(p.author, p.likes, Long::sum);
            authorAvatar.putIfAbsent(p.author, p.avatar);
        }
        List<Map<String, Object>> topAuthors = new ArrayList<>();
        authorLikes.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(5)
                .forEach(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("author", e.getKey());
                    row.put("avatar", authorAvatar.get(e.getKey()));
                    row.put("likes", e.getValue());
                    topAuthors.add(row);
                });
        m.addAttribute("topAuthors", topAuthors);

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

    /** 发布一条微博（分享时刻）。未登录返回 login=true。 */
    @PostMapping("/api/post")
    @ResponseBody
    public Map<String, Object> publish(@RequestParam String text, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c == null) return Map.of("ok", false, "login", true);
        if (text == null || text.isBlank()) return Map.of("ok", false, "error", "内容不能为空");
        String author = (c.label() == null || c.label().isBlank()) ? "我" : c.label();
        Post p = new Post(author, "😀", text.trim(), null, 0, "刚刚");
        repo.save(p);
        return Map.of("ok", true, "id", p.id);
    }

    /** 统计话题热度，生成热搜榜（按话题相关微博总点赞数降序）。 */
    private List<Map<String, Object>> buildHotTopics(List<Post> all) {
        Map<String, Long> heat = new HashMap<>();
        Map<String, Integer> count = new HashMap<>();
        Pattern pattern = Pattern.compile("#([\\p{L}\\p{N}_]+)");
        for (Post p : all) {
            Matcher mt = pattern.matcher(p.text == null ? "" : p.text);
            while (mt.find()) {
                String topic = mt.group(1);
                heat.merge(topic, p.likes, Long::sum);
                count.merge(topic, 1, Integer::sum);
            }
        }
        List<Map<String, Object>> out = new ArrayList<>();
        heat.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("topic", e.getKey());
                    row.put("heat", e.getValue());
                    row.put("heatText", e.getValue() >= 10000
                            ? String.format("%.1f万", e.getValue() / 10000.0) : String.valueOf(e.getValue()));
                    row.put("count", count.get(e.getKey()));
                    out.add(row);
                });
        return out;
    }

    /** 空白字符串归一化为 null，供模板判断「未选择」使用。 */
    private static String norm(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
