package com.billetera.frontend.dto.finanbot;

import java.math.BigDecimal;
import java.util.List;

/** Respuesta de GET /api/analisis/ahorro (asistente de presupuesto y ahorro de FinanBot). */
public record AsistenteAhorro(
        String mes,
        int diasTranscurridos,
        int diasRestantes,
        BigDecimal ingresos,
        BigDecimal gastos,
        BigDecimal gastoProyectado,
        BigDecimal ahorroEstimado,
        BigDecimal ahorroMensualParaMetas,
        List<String> alertas,
        List<String> sugerencias) {

    public static AsistenteAhorro vacio() {
        return new AsistenteAhorro(null, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, List.of(), List.of());
    }
}
