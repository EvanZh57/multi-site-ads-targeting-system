package com.ads.medianews;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication(scanBasePackages = "com.ads")
public class NewsApplication {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("./data/media-news"));
        SpringApplication.run(NewsApplication.class, args);
    }
}
