package com.ads.sso;

import com.ads.common.PasswordHash;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements CommandLineRunner {

    private final UserRepo repo;

    public SeedRunner(UserRepo repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        // 用户名, 密码, 显示名
        String[][] users = {
                {"admin", "admin123", "系统管理员"},
                {"merchant1", "123456", "电商商家·广告投放商"},
                {"media_news", "123456", "新闻站·广告位提供者"},
                {"media_weibo", "123456", "微博站·广告位提供者"},
                {"media_douyin", "123456", "抖音站·广告位提供者"},
                {"alice", "123456", "消费者·小明"},
                {"bob", "123456", "消费者·小红"},
        };
        for (String[] u : users) {
            repo.save(new User(u[0], PasswordHash.hash(u[1]), u[2]));
        }
    }
}
