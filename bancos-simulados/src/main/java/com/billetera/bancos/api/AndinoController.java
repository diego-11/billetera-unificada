package com.billetera.bancos.api;

import com.billetera.bancos.GeneradorDatos;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * FORMATO A (Banco Andino): API REST "moderna", en inglés, montos con signo.
 *   GET /api/v1/accounts/{numero}
 *   GET /api/v1/accounts/{numero}/transactions
 */
@RestController
@RequestMapping("/api/v1/accounts")
@ConditionalOnProperty(name = "banco.formato", havingValue = "A")
public class AndinoController {

    public record Account(String accountNumber, String accountType, double balance, String currency) {
    }

    public record Transaction(String id, String date, String description, double amount) {
    }

    private final GeneradorDatos datos;

    public AndinoController(GeneradorDatos datos) {
        this.datos = datos;
    }

    @GetMapping("/{numero}")
    public Account cuenta(@PathVariable String numero) {
        validar(numero);
        return new Account(numero, datos.tipoCuenta(numero), datos.saldo(numero), "COP");
    }

    @GetMapping("/{numero}/transactions")
    public List<Transaction> transacciones(@PathVariable String numero) {
        validar(numero);
        return datos.movimientos(numero).stream()
                .map(m -> new Transaction(m.referencia(), m.fecha().toString(), m.descripcion(), m.monto()))
                .toList();
    }

    private void validar(String numero) {
        if (!datos.cuentaValida(numero)) {
            throw new CuentaNoEncontradaException(numero);
        }
    }
}
