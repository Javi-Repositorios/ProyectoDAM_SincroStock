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
        	    // 1. Endpoints públicos: El login y una posible ruta de archivos estaticos: Imagenes.
        	    .requestMatchers("/api/trabajadores/login", "/public/**","/error" ).permitAll()

        	    // 2. Rutas exclusivas para el rol DIRECTOR
        	    .requestMatchers(
        	        "/api/trabajadores/**", 
        	        "/api/trabajadores/mejor-vendedor/**", 
        	        "/api/articulos/**",
        	        "/api/articulos/mas-vendido/**",
        	        "/api/clientes/**"
        	    ).hasRole("DIRECTOR")

        	    // 3. Rutas exclusivas para el rol VENDEDOR
        	    .requestMatchers(
        	        "/api/pedidos/**"
        	    ).hasRole("VENDEDOR")

        	    // 4. Rutas compartidas: DEMOSTRACION SIN USO
        	    .requestMatchers(
        	         "/api/pedidos/"
        	       ).hasAnyRole("DIRECTOR", "VENDEDOR")

        	  
        	    
        	    // 5. Resto de peticiones requieren únicamente autenticación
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