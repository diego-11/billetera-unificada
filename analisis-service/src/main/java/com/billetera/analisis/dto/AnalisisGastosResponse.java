package com.billetera.analisis.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Resultado del analista de gastos. Siempre indica el periodo exacto que se analizó y con cuál se comparó,
 * para que el titular sepa de dónde salen las cifras.
 */
public record AnalisisGastosResponse(
        Long titularId,
        String mes,
        LocalDate desde,
        LocalDate hasta,
        String mesComparado,
        LocalDate desdeComparado,
        LocalDate hastaComparado,
        BigDecimal totalGastos,
        BigDecimal totalGastosAnterior,
        BigDecimal diferencia,
        Integer variacionPorcentaje,
        BigDecimal totalIngresos,
        BigDecimal gastoPromedioDiario,
        String mayorCategoria,
        List<CategoriaComparada> categorias,
        List<String> hallazgos) {
}
