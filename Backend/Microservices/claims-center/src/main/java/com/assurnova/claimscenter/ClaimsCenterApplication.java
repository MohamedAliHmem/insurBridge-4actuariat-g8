package com.assurnova.claimscenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ClaimsCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimsCenterApplication.class, args);
    }

}

