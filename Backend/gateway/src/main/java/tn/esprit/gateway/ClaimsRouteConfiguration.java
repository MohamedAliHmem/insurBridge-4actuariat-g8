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
public class ClaimsRouteConfiguration {

    @Bean
    public RouterFunction<ServerResponse> claimsRoute() {
        return route("claims-cb-route")
                .route(path("/api/claims/**"), http())
                .filter(circuitBreaker(
                        "claimsCircuitBreaker",
                        URI.create("forward:/fallback/claims")
                ))
                .filter(lb("claims-center"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> claimsOpenApiRoute() {
        return route("claims-openapi-route")
                .route(path("/claims/v3/api-docs"), http())
                .before(setPath("/v3/api-docs"))
                .filter(lb("claims-center"))
                .build();
    }
}
