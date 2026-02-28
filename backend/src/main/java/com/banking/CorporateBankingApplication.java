package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class CorporateBankingApplication {
    public static void main(String[] args) {
        SpringApplication.run(CorporateBankingApplication.class, args);
    }
}
