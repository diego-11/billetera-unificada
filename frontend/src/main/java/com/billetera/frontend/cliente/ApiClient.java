package com.billetera.frontend.cliente;

import com.billetera.frontend.web.Sesion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Todas las llamadas del frontend pasan por el API GATEWAY (nunca directo a los servicios).
 * Envía el token JWT guardado en sesión y convierte errores HTTP en ApiException.
 */
@Component
public class ApiClient {

    private final RestClient rest;

    public ApiClient(RestClient.Builder builder, @Value("${api.gateway-url}") String gatewayUrl) {
        this.rest = builder
                .baseUrl(gatewayUrl)
                .requestInterceptor((request, body, execution) -> {
                    String token = tokenDeSesion();
                    if (token != null && !token.isBlank()) {
                        request.getHeaders().setBearerAuth(token);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }

    private String tokenDeSesion() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return Sesion.token(attrs.getRequest().getSession(false));
        }
        return null;
    }

    public <T> T get(String uri, Class<T> tipo, Object... vars) {
        return ejecutar(() -> rest.get().uri(uri, vars).retrieve().body(tipo));
    }

    public <T> T get(String uri, ParameterizedTypeReference<T> tipo, Object... vars) {
        return ejecutar(() -> rest.get().uri(uri, vars).retrieve().body(tipo));
    }

    public <T> T post(String uri, Object cuerpo, Class<T> tipo, Object... vars) {
        return ejecutar(() -> {
            RestClient.RequestBodySpec req = rest.post().uri(uri, vars);
            if (cuerpo != null) {
                req.body(cuerpo);
            }
            return req.retrieve().body(tipo);
        });
    }

    public <T> T put(String uri, Object cuerpo, Class<T> tipo, Object... vars) {
        return ejecutar(() -> rest.put().uri(uri, vars).body(cuerpo).retrieve().body(tipo));
    }

    public void delete(String uri, Object... vars) {
        ejecutar(() -> rest.delete().uri(uri, vars).retrieve().toBodilessEntity());
    }

    private <T> T ejecutar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException e) {
            throw new ApiException(e.getStatusCode().value(), mensaje(e));
        } catch (ResourceAccessException e) {
            throw new ApiException(503, "No se pudo conectar con el API Gateway. Verifica que los servicios estén corriendo.");
        }
    }

    private String mensaje(RestClientResponseException e) {
        try {
            Map<?, ?> cuerpo = e.getResponseBodyAs(Map.class);
            if (cuerpo != null && cuerpo.get("error") != null) {
                String error = String.valueOf(cuerpo.get("error"));
                // Respuestas del propio gateway cuando un servicio está caído
                if (e.getStatusCode().value() >= 500 && cuerpo.get("estado") == null) {
                    return "El servicio no está disponible en este momento (" + error + ").";
                }
                return error;
            }
        } catch (Exception ignorada) {
            // el cuerpo no era JSON
        }
        return "Error " + e.getStatusCode().value() + " al comunicarse con el servidor";
    }
}
