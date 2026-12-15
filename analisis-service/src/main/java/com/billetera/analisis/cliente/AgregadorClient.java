package com.billetera.analisis.cliente;

import com.billetera.analisis.service.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * Comunicación entre microservicios: FinanBot lee los datos del titular desde la API REST
 * de agregador-service (red interna de Docker). Nunca entra a la base de datos de otro servicio.
 */
@Component
public class AgregadorClient {

    /** Header con el usuario autenticado que pone el gateway; se reenvía para que agregador valide permisos. */
    static final String HEADER_USUARIO = "X-Usuario-Id";

    private final RestClient rest;

    public AgregadorClient(RestClient.Builder builder, @Value("${servicios.agregador}") String agregadorUrl) {
        SimpleClientHttpRequestFactory tiempos = new SimpleClientHttpRequestFactory();
        tiempos.setConnectTimeout(Duration.ofSeconds(2));
        tiempos.setReadTimeout(Duration.ofSeconds(8));
        this.rest = builder.baseUrl(agregadorUrl).requestFactory(tiempos).build();
    }

    public TitularDto titular(Long titularId) {
        return llamar(() -> rest.get().uri("/api/titulares/{id}", titularId)
                .headers(AgregadorClient::reenviarUsuario)
                .retrieve().body(TitularDto.class));
    }

    /** Movimientos de todas las cuentas del titular en el mes yyyy-MM. */
    public List<MovimientoDto> movimientos(Long titularId, String mes) {
        return llamar(() -> rest.get().uri("/api/movimientos?titularId={id}&mes={mes}", titularId, mes)
                .headers(AgregadorClient::reenviarUsuario)
                .retrieve().body(new ParameterizedTypeReference<List<MovimientoDto>>() { }));
    }

    public List<PresupuestoDto> presupuestos(Long titularId, String mes) {
        return llamar(() -> rest.get().uri("/api/presupuestos?titularId={id}&mes={mes}", titularId, mes)
                .headers(AgregadorClient::reenviarUsuario)
                .retrieve().body(new ParameterizedTypeReference<List<PresupuestoDto>>() { }));
    }

    public List<CuentaDto> cuentas(Long titularId) {
        return llamar(() -> rest.get().uri("/api/cuentas?titularId={id}", titularId)
                .headers(AgregadorClient::reenviarUsuario)
                .retrieve().body(new ParameterizedTypeReference<List<CuentaDto>>() { }));
    }

    /** Si la petición que llegó a FinanBot trae el usuario autenticado, se lo pasamos a agregador. */
    private static void reenviarUsuario(HttpHeaders headers) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest actual = attrs.getRequest();
            String usuario = actual.getHeader(HEADER_USUARIO);
            if (usuario != null && !usuario.isBlank()) {
                headers.set(HEADER_USUARIO, usuario);
            }
        }
    }

    /** Traduce los errores de agregador-service a ApiException con un mensaje entendible. */
    private static <T> T llamar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException e) {
            HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
            if (status == HttpStatus.NOT_FOUND) {
                throw ApiException.noEncontrado("El titular no existe en agregador-service");
            }
            if (status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN) {
                throw new ApiException(status, "No tienes permiso para consultar los datos de este titular");
            }
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "agregador-service respondió con error " + e.getStatusCode().value());
        } catch (ResourceAccessException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "FinanBot no pudo conectarse con agregador-service. Intenta de nuevo en unos segundos.");
        }
    }
}
