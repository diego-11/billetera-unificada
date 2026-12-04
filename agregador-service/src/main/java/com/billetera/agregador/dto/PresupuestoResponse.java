package com.billetera.agregador.dto;

import java.math.BigDecimal;

/** Incluye cuánto se ha gastado en el mes y si el presupuesto ya se superó. */
public record PresupuestoResponse(Long id, Long titularId, String categoria, String mes, BigDecimal montoLimite,
                                  BigDecimal gastado, int porcentaje, boolean excedido) {
}
