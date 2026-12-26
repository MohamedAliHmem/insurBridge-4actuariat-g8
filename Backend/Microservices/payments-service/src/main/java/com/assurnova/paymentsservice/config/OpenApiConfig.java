package com.assurnova.paymentsservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payments Service")
                        .description("Gestion des paiements et indemnisations")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8089")
                                .description("API Gateway")
                ));
    }
}