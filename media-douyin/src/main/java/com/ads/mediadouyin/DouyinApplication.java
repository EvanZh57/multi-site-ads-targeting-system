package com.ads.mediadouyin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication(scanBasePackages = "com.ads")
public class DouyinApplication {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("./data/media-douyin"));
        SpringApplication.run(DouyinApplication.class, args);
    }
}
