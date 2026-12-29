package com.insurbridge.customercenter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * MS1 vérifie lui-même le jeton pour /api/me, car il s'en sert pour savoir QUI est le client.
 * Les autres URL ne passent pas par ce filtre : leurs droits sont contrôlés par la Gateway,
 * et MS2 doit pouvoir appeler /api/customers/{id} avec OpenFeign.
 */
@Configuration
@EnableWebSecurity
public class MySpaceSecurityConfig {

    @Bean
    public SecurityFilterChain mySpaceFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/me", "/api/me/**")
                .csrf(csrf -> csrf.disable()) // l'identité est dans l'en-tête, pas dans un cookie
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
