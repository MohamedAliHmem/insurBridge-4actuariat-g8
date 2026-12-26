package tn.esprit.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.setPath;
import static org.springframework.web.servlet.function.RequestPredicates.path;

@Configuration
public class RiskOpenApiRouteConfiguration {

    @Bean
    public RouterFunction<ServerResponse> riskOpenApiRoute() {
        return route("risk-openapi-route")
                .route(path("/risk/v3/api-docs"), http())
                .before(setPath("/openapi.json"))
                .filter(lb("risk-analytics-center"))
                .build();
    }
}
