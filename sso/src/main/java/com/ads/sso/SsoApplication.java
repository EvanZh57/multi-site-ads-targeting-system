package com.ads.sso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class SsoApplication {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("./data/sso"));
        SpringApplication.run(SsoApplication.class, args);
    }
}
