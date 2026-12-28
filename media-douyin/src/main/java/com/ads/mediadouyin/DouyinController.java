package com.ads.mediadouyin;

import com.ads.common.Contracts;
import com.ads.common.CurrentUser;
import com.ads.common.MediaAdClient;
import com.ads.common.SsoInterceptor;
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
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        m.addAttribute("items", repo.findAll());
        Contracts.AdServe ad = null;
        if (u != null) {
            ad = adClient.requestAd(u.id());
            if (ad != null && ad.adId() != null) {
                adClient.track("impression", ad.adId(), u.id());
            }
        }
        m.addAttribute("ad", ad);
        return "index";
    }

    @GetMapping("/ad/click")
    public String adClick(@RequestParam Long adId, HttpServletRequest req) {
        CurrentUser u = (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
        if (u != null) adClient.track("click", adId, u.id());
        return "redirect:http://localhost:8081/";
    }
}
