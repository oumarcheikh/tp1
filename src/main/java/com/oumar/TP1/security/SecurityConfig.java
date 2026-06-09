package com.oumar.TP1.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration de sécurité.
 *
 * <p>Choix pédagogiques (à adapter en production) :</p>
 * <ul>
 *   <li>l'API REST, Swagger UI et la console H2 sont ouverts pour faciliter
 *       la démonstration et les tests,</li>
 *   <li>CSRF désactivé car l'API est sans état (stateless), ce qui est adapté
 *       à une API REST consommée par des clients non-navigateur,</li>
 *   <li>le reste de l'application reste protégé par authentification.</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    /** Chemins ouverts sans authentification (UI Thymeleaf, documentation, API de démo, H2). */
    private static final String[] PUBLIC_PATHS = {
            "/products/**",
            "/api/products/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/h2/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                // Nécessaire pour que la console H2 (qui utilise des frames) s'affiche.
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
