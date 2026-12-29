package com.ads.mediadouyin;

import com.ads.common.Contracts;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
import com.ads.common.Uid2Identity;
import com.ads.mediadouyin.entities.Video;
import com.ads.mediadouyin.repos.VideoRepo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DouyinController {

    private final VideoRepo repo;
    private final MediaAdClient adClient;

    public DouyinController(VideoRepo repo, MediaAdClient adClient) {
        this.repo = repo;
        this.adClient = adClient;
    }

    @GetMapping("/")
    public String home(HttpServletRequest req, Model m) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        m.addAttribute("items", repo.findAll());
        Contracts.AdServe ad = null;
        if (c != null) {
            ad = adClient.requestAd(c.uid2());
            if (ad != null && ad.adId() != null) {
                adClient.track("impression", ad.adId(), c.uid2());
            }
        }
        m.addAttribute("ad", ad);
        return "index";
    }

    @GetMapping("/ad/click")
    public String adClick(@RequestParam Long adId, HttpServletRequest req) {
        Uid2Identity c = (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
        if (c != null) adClient.track("click", adId, c.uid2());
        return "redirect:http://localhost:8081/";
    }
}
