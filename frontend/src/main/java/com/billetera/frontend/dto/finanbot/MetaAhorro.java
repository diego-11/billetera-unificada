package com.billetera.frontend.dto.finanbot;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Meta de ahorro con su avance, tal como la entrega GET /api/metas. */
public record MetaAhorro(
        Long id,
        Long titularId,
        String nombre,
        BigDecimal montoObjetivo,
        BigDecimal montoAhorrado,
        BigDecimal faltante,
        int porcentaje,
        boolean cumplida,
        LocalDate fechaLimite,
        Integer mesesRestantes,
        BigDecimal ahorroMensualSugerido) {
}
