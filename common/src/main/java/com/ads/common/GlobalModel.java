package com.ads.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** 把当前登录用户注入所有 Thymeleaf 页面模型（模板里用 ${currentUser}）。 */
@ControllerAdvice
public class GlobalModel {

    @ModelAttribute("currentUser")
    public CurrentUser currentUser(HttpServletRequest req) {
        return (CurrentUser) req.getAttribute(SsoInterceptor.ATTR);
    }
}
