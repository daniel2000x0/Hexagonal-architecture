package com.hexagonal.spring.infrastructure.adapters.output.security;

import com.hexagonal.spring.application.ports.output.TokenPort;
import com.hexagonal.spring.domain.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Adaptador de infraestructura que implementa TokenPort usando la librería JJWT.
 * Genera tokens JWT firmados con HMAC-SHA y los valida.
 */
@Component
public class JwtTokenAdapter implements TokenPort {

    private final SecretKey secretKey;  // Clave HMAC derivada del secreto configurado
    private final long expiration;      // Duración del token en milisegundos

    public JwtTokenAdapter(@Value("${jwt.secret}") String secret,
                           @Value("${jwt.expiration}") long expiration) {
        // Convierte el string Base64 en una clave HMAC válida
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    @Override
    public String generarToken(Usuario usuario) {
        Date now = new Date();
        // Construye el JWT con subject = correo, claim "nombre", y firma HMAC
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("nombre", usuario.getNombre())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(secretKey)
                .compact();
    }

    @Override
    public String obtenerCorreoDelToken(String token) {
        // Extrae el subject (correo) del token sin verificar expiración
        return obtenerClaims(token).getSubject();
    }

    @Override
    public boolean validarToken(String token) {
        try {
            obtenerClaims(token);  // Lanza excepción si firma inválida o expiró
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Parsea y verifica la firma del JWT, devolviendo los claims. */
    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
