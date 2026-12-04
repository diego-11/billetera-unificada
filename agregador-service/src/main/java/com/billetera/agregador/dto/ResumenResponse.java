package com.billetera.agregador.dto;

import java.math.BigDecimal;
import java.util.List;

/** Todo lo que muestra el tablero principal en una sola respuesta. */
public record ResumenResponse(Long titularId, String nombre, String mes,
                              BigDecimal saldoTotal, int totalCuentas, List<CuentaResponse> cuentas,
                              BigDecimal gastosMes, BigDecimal ingresosMes, List<GastoCategoria> gastosPorCategoria,
                              List<PresupuestoResponse> presupuestos, List<String> alertas,
                              List<MovimientoResponse> ultimosMovimientos) {
}
