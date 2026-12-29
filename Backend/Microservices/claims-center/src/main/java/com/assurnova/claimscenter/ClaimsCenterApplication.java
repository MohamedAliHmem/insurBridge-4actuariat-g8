package com.assurnova.claimscenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        servers = {
                @Server(url = "http://localhost:8089", description = "API Gateway")
        }
)
@SpringBootApplication
@EnableFeignClients
public class ClaimsCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimsCenterApplication.class, args);
    }

}

