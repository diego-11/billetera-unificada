package com.billetera.analisis.dto;

import java.math.BigDecimal;

/**
 * Presupuesto de una categoría con lo que queda disponible.
 * estado: AL_DIA (menos del 80 %), ATENCION (80 % o más) o EXCEDIDO.
 * disponiblePorDia: lo que se puede gastar cada día que queda del mes sin pasarse (null si el mes terminó).
 */
public record EstadoPresupuesto(
        String categoria,
        BigDecimal montoLimite,
        BigDecimal gastado,
        BigDecimal restante,
        int porcentaje,
        String estado,
        BigDecimal disponiblePorDia) {
}
