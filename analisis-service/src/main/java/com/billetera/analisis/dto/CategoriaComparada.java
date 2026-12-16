package com.billetera.analisis.dto;

import java.math.BigDecimal;

/**
 * Gasto de una categoría en el periodo analizado frente al periodo de comparación.
 * tendencia: SUBIO, BAJO, ESTABLE (variación menor al 5 %), NUEVA (no había gasto antes) o SIN_GASTO (ya no hay gasto).
 * variacionPorcentaje es null cuando antes no había gasto (no se puede calcular).
 */
public record CategoriaComparada(
        String categoria,
        BigDecimal gastado,
        BigDecimal gastadoAnterior,
        BigDecimal diferencia,
        Integer variacionPorcentaje,
        int porcentajeDelTotal,
        String tendencia) {
}
