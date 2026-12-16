package com.billetera.frontend.dto.finanbot;

import java.math.BigDecimal;

/** Gasto de una categoría frente al periodo anterior. tendencia: SUBIO, BAJO, ESTABLE, NUEVA o SIN_GASTO. */
public record CategoriaComparada(
        String categoria,
        BigDecimal gastado,
        BigDecimal gastadoAnterior,
        BigDecimal diferencia,
        Integer variacionPorcentaje,
        int porcentajeDelTotal,
        String tendencia) {
}
