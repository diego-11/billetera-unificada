package com.billetera.analisis.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Resultado del asistente de presupuesto y ahorro.
 * gastoProyectado y ahorroEstimado son ESTIMACIONES al ritmo actual de gasto, no saldos garantizados.
 */
public record AsistenteAhorroResponse(
        Long titularId,
        String mes,
        LocalDate desde,
        LocalDate hasta,
        int diasTranscurridos,
        int diasRestantes,
        BigDecimal ingresos,
        BigDecimal gastos,
        BigDecimal balance,
        BigDecimal gastoProyectado,
        BigDecimal ahorroEstimado,
        BigDecimal presupuestoTotal,
        BigDecimal presupuestoRestante,
        List<EstadoPresupuesto> presupuestos,
        List<MetaResponse> metas,
        BigDecimal ahorroMensualParaMetas,
        List<String> alertas,
        List<String> sugerencias) {
}
