package com.billetera.agregador.integracion;

import com.billetera.agregador.entity.Banco;
import com.billetera.agregador.entity.FormatoApi;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;

/**
 * Punto único para hablar con los bancos.
 *  - Elige el Adapter según el formato del banco.
 *  - Envuelve cada llamada en un CIRCUIT BREAKER (Resilience4j), uno por banco:
 *    si un banco falla varias veces seguidas, el circuito se abre y durante unos
 *    segundos ni siquiera se le llama; el resto de bancos sigue funcionando.
 */
@Component
public class IntegracionBancaria {

    private static final Logger log = LoggerFactory.getLogger(IntegracionBancaria.class);

    private final Map<FormatoApi, BancoAdapter> adapters = new EnumMap<>(FormatoApi.class);
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public IntegracionBancaria(List<BancoAdapter> lista, CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        lista.forEach(a -> adapters.put(a.formato(), a));
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    public ResultadoConsulta consultar(Banco banco, String numeroCuenta) {
        if (!banco.isActivo()) {
            return ResultadoConsulta.noDisponible(banco.getNombre() + " está desactivado en el sistema");
        }
        BancoAdapter adapter = adapters.get(banco.getFormato());
        String urlBase = banco.getUrlApi().replaceAll("/+$", "");
        String nombre = banco.getNombre();

        return circuitBreakerFactory.create("banco-" + banco.getCodigo()).run(
                () -> {
                    try {
                        return ResultadoConsulta.ok(adapter.consultar(urlBase, numeroCuenta));
                    } catch (HttpClientErrorException.NotFound e) {
                        // 404 es una respuesta válida del banco, no una falla: no debe abrir el circuito
                        return ResultadoConsulta.noEncontrada();
                    }
                },
                error -> fallback(nombre, error));
    }

    /** FALLBACK: se ejecuta cuando el banco falla o el circuito está abierto. */
    private ResultadoConsulta fallback(String banco, Throwable error) {
        Throwable causa = raiz(error);
        log.warn("Fallback para {}: {}", banco, causa.toString());
        if (contiene(error, CallNotPermittedException.class)) {
            return ResultadoConsulta.noDisponible(banco + " no está disponible (circuito abierto: "
                    + "se reintentará en unos segundos). Se muestran los últimos datos guardados.");
        }
        if (contiene(error, TimeoutException.class)) {
            return ResultadoConsulta.noDisponible(banco + " tardó demasiado en responder. "
                    + "Se muestran los últimos datos guardados.");
        }
        return ResultadoConsulta.noDisponible(banco + " no responde en este momento. "
                + "Se muestran los últimos datos guardados.");
    }

    private static Throwable raiz(Throwable t) {
        Throwable actual = t;
        while (actual.getCause() != null && actual.getCause() != actual) {
            actual = actual.getCause();
        }
        return actual;
    }

    private static boolean contiene(Throwable t, Class<? extends Throwable> tipo) {
        for (Throwable actual = t; actual != null; actual = actual.getCause()) {
            if (tipo.isInstance(actual)) {
                return true;
            }
            if (actual.getCause() == actual) {
                break;
            }
        }
        return false;
    }
}
