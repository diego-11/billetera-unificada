package com.billetera.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Valida el token JWT en todas las rutas protegidas, responde 401 si falta o es inválido,
 * borra cualquier cabecera X-Usuario-Id enviada por el cliente y reenvía el id real del JWT.
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    public static final String HEADER_USUARIO_ID = "X-Usuario-Id";
    private static final String PREFIJO_BEARER = "Bearer ";
    private static final Set<String> RUTAS_PUBLICAS = Set.of(
            "/api/usuarios/login",
            "/api/usuarios/registro"
    );

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public JwtAuthFilter(JwtService jwtService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ruta = exchange.getRequest().getURI().getRawPath();

        // Primero se elimina cualquier X-Usuario-Id que envíe el cliente para evitar suplantación
        ServerHttpRequest.Builder reqBuilder = exchange.getRequest().mutate()
                .headers(headers -> headers.remove(HEADER_USUARIO_ID));

        if (RUTAS_PUBLICAS.contains(ruta)) {
            return chain.filter(exchange.mutate().request(reqBuilder.build()).build());
        }

        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith(PREFIJO_BEARER)) {
            return noAutorizado(exchange, "Debes iniciar sesión para acceder a este recurso");
        }

        String token = auth.substring(PREFIJO_BEARER.length()).trim();
        if (token.isEmpty()) {
            return noAutorizado(exchange, "Token JWT vacío");
        }

        String usuarioId;
        try {
            usuarioId = jwtService.extraerUsuarioId(token);
        } catch (JwtException | IllegalArgumentException e) {
            return noAutorizado(exchange, "Token JWT inválido o expirado");
        }

        reqBuilder.header(HEADER_USUARIO_ID, usuarioId);
        return chain.filter(exchange.mutate().request(reqBuilder.build()).build());
    }

    private Mono<Void> noAutorizado(ServerWebExchange exchange, String mensaje) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("fecha", LocalDateTime.now().toString());
        body.put("estado", HttpStatus.UNAUTHORIZED.value());
        body.put("error", mensaje);

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = ("{\"estado\":401,\"error\":\"" + mensaje + "\"}").getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
