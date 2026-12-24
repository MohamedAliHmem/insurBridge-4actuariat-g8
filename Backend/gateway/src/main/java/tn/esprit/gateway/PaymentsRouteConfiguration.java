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
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.setPath;
import static org.springframework.web.servlet.function.RequestPredicates.path;

@Configuration
public class PaymentsRouteConfiguration {

    @Bean
    public RouterFunction<ServerResponse> paymentsRoute() {
        return route("payments-route")
                .route(path("/api/payments/**"), http())
                .filter(circuitBreaker(
                        "paymentsCircuitBreaker",
                        URI.create("forward:/fallback/payments")
                ))
                .filter(lb("payments-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> compensationsRoute() {
        return route("compensations-route")
                .route(path("/api/compensations/**"), http())
                .filter(circuitBreaker(
                        "compensationsCircuitBreaker",
                        URI.create("forward:/fallback/compensations")
                ))
                .filter(lb("payments-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> paymentsOpenApiRoute() {
        return route("payments-openapi-route")
                .route(path("/payments/v3/api-docs"), http())
                .before(setPath("/v3/api-docs"))
                .filter(lb("payments-service"))
                .build();
    }
}