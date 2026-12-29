package tn.esprit.gateway;

import java.net.URI;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions.circuitBreaker;
import static org.springframework.web.servlet.function.RequestPredicates.path;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.setPath;

@Configuration
public class CustomerRouteConfiguration {

    @Bean
    public RouterFunction<ServerResponse> customerRoute() {
        return route("customer-route")
                .route(path("/api/customers/**"), http())
                .filter(circuitBreaker(
                        "customerCircuitBreaker",
                        URI.create("forward:/fallback/customers")
                ))
                .filter(lb("customer-center"))
                .build();
    }

    /** Espace du client connecté, géré par MS1. */
    @Bean
    public RouterFunction<ServerResponse> mySpaceRoute() {
        return route("my-space-route")
                .route(path("/api/me/**"), http())
                .filter(circuitBreaker(
                        "mySpaceCircuitBreaker",
                        URI.create("forward:/fallback/customers")
                ))
                .filter(lb("customer-center"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> customerOpenApiRoute() {
        return route("customer-openapi-route")
                .route(path("/customer/v3/api-docs"), http())
                .before(setPath("/v3/api-docs"))
                .filter(lb("customer-center"))
                .build();
    }
}