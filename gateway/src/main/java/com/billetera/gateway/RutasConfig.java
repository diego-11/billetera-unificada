package com.billetera.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Patrón API GATEWAY: el frontend (o Postman) solo conoce http://gateway:8080
 * y el gateway reenvía cada petición al microservicio que corresponde según la ruta.
 */
@Configuration
public class RutasConfig {

    @Bean
    public RouteLocator rutas(RouteLocatorBuilder builder,
                              @Value("${servicios.usuarios}") String usuarios,
                              @Value("${servicios.agregador}") String agregador,
                              @Value("${servicios.analisis}") String analisis) {
        return builder.routes()
                .route("usuarios-service", r -> r
                        .path("/api/usuarios/**")
                        .uri(usuarios))
                .route("agregador-service", r -> r
                        .path("/api/titulares/**", "/api/bancos/**", "/api/cuentas/**",
                                "/api/presupuestos/**", "/api/movimientos/**", "/api/categorias/**")
                        .uri(agregador))
                .route("analisis-service", r -> r
                        .path("/api/analisis/**", "/api/metas/**")
                        .uri(analisis))
                .build();
    }
}
