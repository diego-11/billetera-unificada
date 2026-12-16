package com.billetera.analisis.service;

import com.billetera.analisis.cliente.MovimientoDto;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;

/** Reglas comunes para decidir qué periodo se analiza. */
public final class Periodos {

    private Periodos() {
    }

    /** Lee un mes yyyy-MM; si viene vacío usa el valor por defecto. Rechaza meses futuros. */
    public static YearMonth parsearMes(String texto, YearMonth porDefecto) {
        YearMonth mes;
        if (texto == null || texto.isBlank()) {
            mes = porDefecto;
        } else {
            try {
                mes = YearMonth.parse(texto.trim());
            } catch (DateTimeParseException e) {
                throw ApiException.invalido("El mes debe tener formato yyyy-MM");
            }
        }
        if (mes.isAfter(YearMonth.now())) {
            throw ApiException.invalido("No hay datos de meses futuros");
        }
        return mes;
    }

    /**
     * Último día que cubre el análisis: fin de mes si el mes ya terminó; si es el mes en curso,
     * el último día con movimientos (o hoy si aún no hay ninguno).
     */
    public static LocalDate hastaConDatos(List<MovimientoDto> movimientos, YearMonth mes) {
        if (!mes.equals(YearMonth.now())) {
            return mes.atEndOfMonth();
        }
        LocalDate hoy = LocalDate.now();
        return movimientos.stream().map(MovimientoDto::fecha).filter(f -> YearMonth.from(f).equals(mes))
                .max(Comparator.naturalOrder())
                .filter(f -> f.isAfter(hoy))
                .orElse(hoy);
    }

    public static boolean esMesEnCurso(YearMonth mes) {
        return mes.equals(YearMonth.now());
    }
}
