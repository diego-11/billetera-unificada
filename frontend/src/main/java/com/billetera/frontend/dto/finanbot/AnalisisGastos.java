package com.billetera.frontend.dto.finanbot;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Respuesta de GET /api/analisis/gastos (analista de gastos de FinanBot). */
public record AnalisisGastos(
        String mes,
        LocalDate desde,
        LocalDate hasta,
        String mesComparado,
        LocalDate desdeComparado,
        LocalDate hastaComparado,
        BigDecimal totalGastos,
        BigDecimal totalGastosAnterior,
        Integer variacionPorcentaje,
        BigDecimal totalIngresos,
        BigDecimal gastoPromedioDiario,
        String mayorCategoria,
        List<CategoriaComparada> categorias,
        List<String> hallazgos) {

    /** Respuesta vacía para cuando FinanBot no está disponible. */
    public static AnalisisGastos vacio() {
        return new AnalisisGastos(null, null, null, null, null, null, BigDecimal.ZERO, BigDecimal.ZERO, null,
                BigDecimal.ZERO, BigDecimal.ZERO, null, List.of(), List.of());
    }
}
