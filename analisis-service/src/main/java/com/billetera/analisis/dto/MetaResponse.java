package com.billetera.analisis.dto;

import com.billetera.analisis.entity.MetaAhorro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

/**
 * Meta con su avance calculado. ahorroMensualSugerido = lo que falta / meses que quedan hasta la fecha límite
 * (null si la meta no tiene fecha o ya se cumplió).
 */
public record MetaResponse(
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

    public static MetaResponse de(MetaAhorro m) {
        BigDecimal faltante = m.getMontoObjetivo().subtract(m.getMontoAhorrado()).max(BigDecimal.ZERO);
        int porcentaje = m.getMontoAhorrado().multiply(BigDecimal.valueOf(100))
                .divide(m.getMontoObjetivo(), 0, RoundingMode.DOWN).min(BigDecimal.valueOf(100)).intValue();
        boolean cumplida = faltante.signum() == 0;

        Integer meses = null;
        BigDecimal sugerido = null;
        if (m.getFechaLimite() != null) {
            Period p = Period.between(LocalDate.now(), m.getFechaLimite());
            meses = Math.max(0, p.getYears() * 12 + p.getMonths());
            if (!cumplida) {
                // Si queda menos de un mes, lo que falta hay que ahorrarlo este mes
                sugerido = faltante.divide(BigDecimal.valueOf(Math.max(1, meses)), 0, RoundingMode.CEILING);
            }
        }
        return new MetaResponse(m.getId(), m.getTitularId(), m.getNombre(), m.getMontoObjetivo(),
                m.getMontoAhorrado(), faltante, porcentaje, cumplida, m.getFechaLimite(), meses, sugerido);
    }
}
