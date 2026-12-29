package com.assurnova.claimscenter.config;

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
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * MS3 vérifie lui-même le jeton pour les décisions, car il enregistre QUI a décidé.
 * Les autres URL ne passent pas par ce filtre : leurs droits sont contrôlés par la Gateway,
 * et MS1 doit pouvoir appeler /api/claims avec OpenFeign.
 */
@Configuration
@EnableWebSecurity
public class DecisionSecurityConfig {

    @Bean
    public SecurityFilterChain decisionFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(PathPatternRequestMatcher.withDefaults()
                        .matcher(HttpMethod.PATCH, "/api/claims/*/status"))
                .csrf(csrf -> csrf.disable()) // l'identité est dans l'en-tête, pas dans un cookie
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("GESTIONNAIRE"))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(rolesConverter())));
        return http.build();
    }

    /** Comme dans la Gateway : le rôle Keycloak GESTIONNAIRE devient ROLE_GESTIONNAIRE. */
    private static JwtAuthenticationConverter rolesConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(DecisionSecurityConfig::readRoles);
        return converter;
    }

    private static Collection<GrantedAuthority> readRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }
}
