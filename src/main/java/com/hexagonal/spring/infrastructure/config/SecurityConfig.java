package com.hexagonal.spring.infrastructure.config;

import com.hexagonal.spring.infrastructure.adapters.input.rest.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/** Configuración de seguridad de Spring Security: JWT stateless, CORS, y rutas públicas. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CORS: permite peticiones desde cualquier origen
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // CSRF deshabilitado (API REST stateless con JWT)
                .csrf(csrf -> csrf.disable())
                // Sin sesiones del lado del servidor
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Necesario para que el filtro JWT se ejecute en la posición correcta
                .httpBasic(httpBasic -> {})
                // Configuración de autorización por ruta y rol
                .authorizeHttpRequests(auth -> auth
                        // Auth: público (login y registro)
                        .requestMatchers("/api/auth/**").permitAll()
                        // Consola H2 y Swagger: público
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        // API protegida: requiere autenticación
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll()
                )
                // Necesario para que la consola H2 funcione con frame options
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                // Agrega el filtro JWT antes que el filtro de autenticación básica
                .addFilterBefore(jwtAuthenticationFilter, org.springframework.security.web.authentication.www.BasicAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
