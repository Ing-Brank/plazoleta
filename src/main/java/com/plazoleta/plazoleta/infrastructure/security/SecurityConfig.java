package com.plazoleta.plazoleta.infrastructure.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Restaurantes y empleados
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/restaurants/*/employees").hasRole("PROPIETARIO")
                        .requestMatchers(HttpMethod.GET, "/api/v1/restaurants", "/api/v1/restaurants/*/dishes")
                                .hasRole("CLIENTE")
                        // Platos
                        .requestMatchers(HttpMethod.POST, "/api/v1/dishes").hasRole("PROPIETARIO")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/dishes/*").hasRole("PROPIETARIO")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/dishes/*").hasRole("PROPIETARIO")
                        // Pedidos
                        .requestMatchers(HttpMethod.POST, "/api/v1/orders").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/cancel").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/orders").hasRole("EMPLEADO")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/assign",
                                "/api/v1/orders/*/ready", "/api/v1/orders/*/deliver").hasRole("EMPLEADO")
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) ->
                                writeError(res, HttpServletResponse.SC_UNAUTHORIZED, "No autenticado"))
                        .accessDeniedHandler((req, res, e) ->
                                writeError(res, HttpServletResponse.SC_FORBIDDEN, "No tienes permisos para esta acción")))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
