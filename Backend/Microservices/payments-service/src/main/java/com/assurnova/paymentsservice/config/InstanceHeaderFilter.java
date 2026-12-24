package com.assurnova.paymentsservice.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Ajoute l'en-tête X-Served-By (nom-du-service:port) à chaque réponse.
 * Permet de prouver la répartition de charge entre deux instances.
 */
@Component
public class InstanceHeaderFilter extends OncePerRequestFilter {

    @Value("${spring.application.name}")
    private String appName;

    @Value("${server.port}")
    private String port;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        response.setHeader("X-Served-By", appName + ":" + port);
        chain.doFilter(request, response);
    }
}