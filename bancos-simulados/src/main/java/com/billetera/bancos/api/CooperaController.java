package com.billetera.bancos.api;

import com.billetera.bancos.GeneradorDatos;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.util.List;

/**
 * FORMATO C (CooperaCafé): una sola llamada devuelve cuenta + transacciones,
 * valores en CENTAVOS (enteros) y fechas como timestamp en milisegundos.
 *   GET /coop/socios/{numero}/estado
 */
@RestController
@RequestMapping("/coop/socios")
@ConditionalOnProperty(name = "banco.formato", havingValue = "C")
public class CooperaController {

    public record CuentaC(String num, String modalidad, long saldoCentavos) {
    }

    public record TransaccionC(String codigo, long timestamp, String detalle, long valorCentavos) {
    }

    public record Estado(CuentaC cuenta, List<TransaccionC> transacciones) {
    }

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private final GeneradorDatos datos;

    public CooperaController(GeneradorDatos datos) {
        this.datos = datos;
    }

    @GetMapping("/{numero}/estado")
    public Estado estado(@PathVariable String numero) {
        if (!datos.cuentaValida(numero)) {
            throw new CuentaNoEncontradaException(numero);
        }
        CuentaC cuenta = new CuentaC(numero, datos.tipoCuenta(numero), Math.round(datos.saldo(numero) * 100));
        List<TransaccionC> transacciones = datos.movimientos(numero).stream()
                .map(m -> new TransaccionC(m.referencia(),
                        m.fecha().atTime(12, 0).atZone(ZONA).toInstant().toEpochMilli(),
                        m.descripcion(), Math.round(m.monto() * 100)))
                .toList();
        return new Estado(cuenta, transacciones);
    }
}
