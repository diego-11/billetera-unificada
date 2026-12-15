package com.billetera.analisis.cliente;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Movimiento unificado de agregador-service. monto < 0 = gasto (EGRESO), monto > 0 = ingreso. */
public record MovimientoDto(Long id, Long cuentaId, String bancoNombre, LocalDate fecha, String descripcion,
                            BigDecimal monto, String tipo, String categoria) {

    public boolean esGasto() {
        return monto != null && monto.signum() < 0;
    }

    public boolean esIngreso() {
        return monto != null && monto.signum() > 0;
    }
}
