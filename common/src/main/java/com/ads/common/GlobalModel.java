package com.ads.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** 把当前身份注入所有 Thymeleaf 页面模型（模板里用 ${currentUser} 与 ${consumer}）。 */
@ControllerAdvice
public class GlobalModel {

    @ModelAttribute("currentUser")
    public CurrentUser currentUser(HttpServletRequest req) {
        return (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
    }

    @ModelAttribute("consumer")
    public Uid2Identity consumer(HttpServletRequest req) {
        return (Uid2Identity) req.getAttribute(SsoInterceptor.UID2_ATTR);
    }
}
