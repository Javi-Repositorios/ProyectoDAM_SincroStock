package com.proyecto.server_backend.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.proyecto.server_backend.security.JwtFilter;

/**
 * @author Javier Martinez Sodric
 * La clase SecurityConfig almacena el Bean de la cadena de filtros, donde se especifican los parámetros de csrf, cors, tipo de sesiones, y 
 * la clasificación de rutas de la API con autorizaciones, además, incrusta el Filtro JWTFilter en la cadena de filtros.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Parseo explícito para evitar fallos de conversión de String a List
    @Value("#{'${cors.allowed-origins}'.split(',')}")
    private List<String> allowedOrigins;

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/trabajadores/login").permitAll()
                .requestMatchers("/public/**", "/error").permitAll()
                .requestMatchers(
                    "/api/trabajadores/**", 
                    "/api/articulos/**",
                    "/api/clientes/**"
                ).hasRole("DIRECTOR")
                .requestMatchers("/api/pedidos/**").hasRole("VENDEDOR")
                .anyRequest().authenticated()
            );

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Asignación de orígenes parseados
        config.setAllowedOrigins(allowedOrigins);
        
        // Permitir todos los métodos HTTP estándar
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"));
        
        // Permitir todas las cabeceras entrantes para evitar rechazos en el preflight
        config.setAllowedHeaders(List.of("*"));
        
        // Exponer la cabecera Authorization al frontend
        config.setExposedHeaders(List.of("Authorization"));
        
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}