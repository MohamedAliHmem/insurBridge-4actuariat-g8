
package tn.esprit.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/policies")
    public ResponseEntity<Map<String, Object>> policiesFallback() {
        return unavailable("Policies");
    }

    @RequestMapping("/payments")
    public ResponseEntity<Map<String, Object>> paymentsFallback() {
        return unavailable("Payments");
    }

    @RequestMapping("/compensations")
    public ResponseEntity<Map<String, Object>> compensationsFallback() {
        return unavailable("Compensations");
    }

    @RequestMapping("/claims")
    public ResponseEntity<Map<String, Object>> claimsFallback() {
        return unavailable("Claims");
    }

    private ResponseEntity<Map<String, Object>> unavailable(String service) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "message", "Service " + service + " temporairement indisponible",
                "degraded", true
        ));
    }
}
