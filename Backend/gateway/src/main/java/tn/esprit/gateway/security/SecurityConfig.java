package tn.esprit.gateway.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

/**
 * Sécurité de la Gateway : chaque requête doit porter un jeton JWT signé par Keycloak.
 * Pas de jeton valide : 401. Jeton valide mais mauvais rôle : 403.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Noms des rôles créés dans le realm "insurbridge"
    private static final String CLIENT = "CLIENT";
    private static final String AGENT = "AGENT";
    private static final String GESTIONNAIRE = "GESTIONNAIRE";
    private static final String ADMIN = "ADMIN";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        AuthenticationEntryPoint unauthorized = (request, response, ex) ->
                writeError(response, 401, "Unauthorized", "Connexion requise : jeton absent, invalide ou expiré.");

        AccessDeniedHandler forbidden = (request, response, ex) ->
                writeError(response, 403, "Forbidden", "Votre rôle ne permet pas cette action.");

        http
                // CSRF vise les sites qui identifient l'utilisateur par un cookie.
                // Ici, l'identité est dans l'en-tête Authorization : il n'y a pas de cookie à détourner.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Les règles sont lues dans l'ordre : la première qui correspond s'applique
                .authorizeHttpRequests(auth -> auth

                        // Redirections internes de la Gateway (fallback du Circuit Breaker)
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()

                        // Public : état de la Gateway et documentation Swagger
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/*/v3/api-docs").permitAll()

                        // Espace client : MS1 ne renvoie que les données du propriétaire du jeton
                        .requestMatchers("/api/me/**").hasRole(CLIENT)

                        // MS1 Customer
                        .requestMatchers(HttpMethod.PATCH, "/api/customers/*/status").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/customers/**").hasAnyRole(AGENT, GESTIONNAIRE, ADMIN)
                        .requestMatchers("/api/customers/**").hasAnyRole(AGENT, ADMIN)

                        // MS2 Policy
                        .requestMatchers(HttpMethod.GET, "/api/policies/**").hasAnyRole(AGENT, GESTIONNAIRE, ADMIN)
                        .requestMatchers("/api/policies/**").hasAnyRole(AGENT, ADMIN)

                        // MS3 Claims : seul le gestionnaire décide
                        .requestMatchers(HttpMethod.PATCH, "/api/claims/*/status").hasRole(GESTIONNAIRE)
                        .requestMatchers(HttpMethod.GET, "/api/claims/**").hasAnyRole(AGENT, GESTIONNAIRE, ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/claims/**").hasRole(AGENT)
                        .requestMatchers(HttpMethod.PUT, "/api/claims/*").hasRole(AGENT)
                        .requestMatchers(HttpMethod.DELETE, "/api/claims/*").hasRole(AGENT)

                        // MS4 Payments
                        .requestMatchers("/api/payments/**").hasAnyRole(AGENT, ADMIN)
                        .requestMatchers("/api/compensations/**").hasAnyRole(GESTIONNAIRE, ADMIN)

                        // MS5 Risk Analytics
                        .requestMatchers("/api/risk-assessments/**", "/api/risks/**").hasAnyRole(GESTIONNAIRE, ADMIN)

                        // Tout le reste est refusé : un oubli ne laisse jamais une API ouverte
                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakRolesConverter()))
                )
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden)
                );

        return http.build();
    }

    /**
     * Keycloak écrit les rôles dans realm_access.roles, un endroit que Spring ne lit pas seul.
     * On les traduit : AGENT devient ROLE_AGENT, le format attendu par hasRole("AGENT").
     */
    private JwtAuthenticationConverter keycloakRolesConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setPrincipalClaimName("preferred_username");
        converter.setJwtGrantedAuthoritiesConverter(SecurityConfig::readRoles);
        return converter;
    }

    static Collection<GrantedAuthority> readRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    /** Même format d'erreur que les microservices : le front affiche "message". */
    private static void writeError(HttpServletResponse response, int status, String error, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(
                "{\"status\":%d,\"error\":\"%s\",\"message\":\"%s\"}".formatted(status, error, message));
    }
}
