package com.ads.mediaweibo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication(scanBasePackages = "com.ads")
public class WeiboApplication {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("./data/media-weibo"));
        SpringApplication.run(WeiboApplication.class, args);
    }
}
