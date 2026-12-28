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
public class RiskOpenApiRouteConfiguration {

    @Bean
    public RouterFunction<ServerResponse> riskAssessmentsRoute() {
        return route("risk-assessments-route")
                .route(path("/api/risk-assessments/**"), http())
                .filter(circuitBreaker(
                        "riskCircuitBreaker",
                        URI.create("forward:/fallback/risk-assessments")
                ))
                .filter(lb("risk-analytics-center"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> riskOpenApiRoute() {
        return route("risk-openapi-route")
                .route(path("/risk/v3/api-docs"), http())
                .before(setPath("/openapi.json"))
                .filter(lb("risk-analytics-center"))
                .build();
    }
}
