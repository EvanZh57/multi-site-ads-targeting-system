package com.ads.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** 把当前身份与各站点地址注入所有 Thymeleaf 页面模型（模板里用 ${currentUser}、${consumer} 及 ${ssoUrl} 等）。 */
@ControllerAdvice
public class GlobalModel {

    @Value("${app.sso.base-url:http://localhost:8080}")
    private String ssoUrl;
    @Value("${app.ecommerce.base-url:http://localhost:8081}")
    private String ecomUrl;
    @Value("${app.ad-platform.base-url:http://localhost:8082}")
    private String adUrl;
    @Value("${app.news.base-url:http://localhost:8083}")
    private String newsUrl;
    @Value("${app.weibo.base-url:http://localhost:8084}")
    private String weiboUrl;
    @Value("${app.douyin.base-url:http://localhost:8085}")
    private String douyinUrl;

    @ModelAttribute("currentUser")
    public CurrentUser currentUser(HttpServletRequest req) {
        return (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
    }

    @ModelAttribute("consumer")
    public Uid2Identity consumer(HttpServletRequest req) {
        return (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
    }

    @ModelAttribute("ssoUrl")
    public String ssoUrl() { return ssoUrl; }
    @ModelAttribute("ecomUrl")
    public String ecomUrl() { return ecomUrl; }
    @ModelAttribute("adUrl")
    public String adUrl() { return adUrl; }
    @ModelAttribute("newsUrl")
    public String newsUrl() { return newsUrl; }
    @ModelAttribute("weiboUrl")
    public String weiboUrl() { return weiboUrl; }
    @ModelAttribute("douyinUrl")
    public String douyinUrl() { return douyinUrl; }
}
