package com.insurbridge.customercenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(
        servers = {
                @Server(url = "http://localhost:8089", description = "API Gateway")
        }
)

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class CustomerCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerCenterApplication.class, args);
    }

}
