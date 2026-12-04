package com.billetera.bancos.api;

import com.billetera.bancos.GeneradorDatos;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * FORMATO B (Banco Pacífico): API "antigua", snake_case, saldo como TEXTO con formato
 * colombiano ("1.250.000,50"), fechas dd/MM/yyyy, valores positivos + naturaleza D/C.
 *   GET /pacifico/saldo?cuenta=...
 *   GET /pacifico/movimientos?cuenta=...
 */
@RestController
@RequestMapping("/pacifico")
@ConditionalOnProperty(name = "banco.formato", havingValue = "B")
public class PacificoController {

    public record Saldo(@JsonProperty("numero_cuenta") String numeroCuenta,
                        @JsonProperty("tipo_producto") String tipo,
                        @JsonProperty("saldo_disponible") String saldoDisponible) {
    }

    public record MovimientoB(String ref, String fecha, String concepto, double valor, String naturaleza) {
    }

    public record Movimientos(String cuenta, List<MovimientoB> movimientos) {
    }

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final GeneradorDatos datos;

    public PacificoController(GeneradorDatos datos) {
        this.datos = datos;
    }

    @GetMapping("/saldo")
    public Saldo saldo(@RequestParam String cuenta) {
        validar(cuenta);
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.of("es", "CO")));
        return new Saldo(cuenta, datos.tipoCuenta(cuenta), formato.format(datos.saldo(cuenta)));
    }

    @GetMapping("/movimientos")
    public Movimientos movimientos(@RequestParam String cuenta) {
        validar(cuenta);
        List<MovimientoB> lista = datos.movimientos(cuenta).stream()
                .map(m -> new MovimientoB(m.referencia(), m.fecha().format(FECHA), m.descripcion(),
                        Math.abs(m.monto()), m.monto() < 0 ? "D" : "C"))
                .toList();
        return new Movimientos(cuenta, lista);
    }

    private void validar(String numero) {
        if (!datos.cuentaValida(numero)) {
            throw new CuentaNoEncontradaException(numero);
        }
    }
}
