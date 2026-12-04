package com.billetera.agregador.integracion;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Movimiento en formato común. monto negativo = gasto. */
public record MovimientoExterno(String referencia, LocalDate fecha, String descripcion, BigDecimal monto) {
}
