package com.billetera.analisis.cliente;

import java.math.BigDecimal;

/** Presupuesto mensual por categoría, con lo gastado ya calculado por agregador-service. */
public record PresupuestoDto(Long id, String categoria, String mes, BigDecimal montoLimite, BigDecimal gastado,
                             int porcentaje, boolean excedido) {
}
