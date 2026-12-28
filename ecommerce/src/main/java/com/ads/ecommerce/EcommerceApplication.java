package com.ads.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication(scanBasePackages = "com.ads")
public class EcommerceApplication {

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("./data/ecommerce"));
        SpringApplication.run(EcommerceApplication.class, args);
    }
}
