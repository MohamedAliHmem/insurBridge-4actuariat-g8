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

@Configuration
public class PolicyRouteConfiguration {

    @Bean
    public RouterFunction<ServerResponse> policyRoute() {
        return route("policy-route")
                .route(path("/api/policies/**"), http())
                .filter(circuitBreaker(
                        "policyCircuitBreaker",
                        URI.create("forward:/fallback/policies")
                ))
                .filter(lb("ms2-policy"))
                .build();
    }
}
