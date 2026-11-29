
package tn.esprit.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/policies")
    public Mono<ResponseEntity<Map<String, Object>>> policiesFallback() {
        return unavailable("Policies");
    }

    @RequestMapping("/payments")
    public Mono<ResponseEntity<Map<String, Object>>> paymentsFallback() {
        return unavailable("Payments");
    }

    @RequestMapping("/compensations")
    public Mono<ResponseEntity<Map<String, Object>>> compensationsFallback() {
        return unavailable("Compensations");
    }

    private Mono<ResponseEntity<Map<String, Object>>> unavailable(String service) {
        return Mono.just(
                ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                        "message", "Service " + service + " temporairement indisponible",
                        "degraded", true
                ))
        );
    }
}
