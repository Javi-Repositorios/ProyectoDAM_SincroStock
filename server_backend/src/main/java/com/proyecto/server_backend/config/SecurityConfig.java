package com.proyecto.server_backend.config;


import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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

	
	// Inyección de la propiedad desde application.properties / variables de entorno
    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;
	
	
    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        
    	
        // Spring Security
        http
        .csrf(csrf -> csrf.disable()) // Correcto en APIs Stateless mediante JWT
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
        	    // 0. Permitir siempre preflight CORS (método OPTIONS)
        	    .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()

        	    // 1. Endpoints públicos explícitos
        	    .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/trabajadores/login").permitAll()
        	    .requestMatchers("/public/**", "/error").permitAll()

        	    // 2. Rutas del DIRECTOR (ahora /api/trabajadores/** no atrapará el login POST)
        	    .requestMatchers(
        	        "/api/trabajadores/**", 
        	        "/api/articulos/**",
        	        "/api/clientes/**"
        	    ).hasRole("DIRECTOR")

        	    // 3. Rutas del VENDEDOR
        	    .requestMatchers("/api/pedidos/**").hasRole("VENDEDOR")

        	    // 4. Resto de peticiones autenticadas
        	    .anyRequest().authenticated()
        	);
        
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        
    
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Asignación de la lista inyectada dinámicamente
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}