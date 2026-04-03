package com.example.trading;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.trading")
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
