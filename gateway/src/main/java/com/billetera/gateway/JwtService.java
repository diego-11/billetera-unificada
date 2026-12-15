package com.billetera.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/** Valida la firma y vigencia del JWT emitido por usuarios-service. */
@Service
public class JwtService {

    private final SecretKey clave;

    public JwtService(@Value("${jwt.secret}") String secreto) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    public String extraerUsuarioId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        String usuarioId = claims.getSubject();
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new IllegalArgumentException("Token sin identificador de usuario");
        }
        return usuarioId;
    }
}
