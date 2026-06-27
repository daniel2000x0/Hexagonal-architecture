package com.hexagonal.spring.infrastructure.adapters.input.rest.filter;

import com.hexagonal.spring.application.ports.output.TokenPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro de Spring Security que intercepta cada request HTTP,
 * extrae el JWT del header Authorization, lo valida y establece
 * el contexto de seguridad si es válido.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenPort tokenPort;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(TokenPort tokenPort, UserDetailsService userDetailsService) {
        this.tokenPort = tokenPort;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. Extraer el header Authorization
        String authHeader = request.getHeader("Authorization");

        // Si no hay header o no empieza con "Bearer ", continua sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraer el token (después de "Bearer ")
        String token = authHeader.substring(7);

        // 3. Validar el token
        if (!tokenPort.validarToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Obtener el correo del token (subject)
        String correo = tokenPort.obtenerCorreoDelToken(token);

        // 5. Si el correo existe y no hay autenticación previa, cargar UserDetails
        if (correo != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(correo);

            // Crear el token de autenticación de Spring Security
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Establecer la autenticación en el contexto de seguridad
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        // 6. Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}
