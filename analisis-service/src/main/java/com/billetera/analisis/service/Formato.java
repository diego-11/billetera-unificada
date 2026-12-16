package com.billetera.analisis.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/** Utilidades para que FinanBot escriba montos, porcentajes y meses como los lee una persona en Colombia. */
public final class Formato {

    private static final Locale CO = Locale.of("es", "CO");

    private Formato() {
    }

    /** 1850000 -> "$1.850.000" */
    public static String pesos(BigDecimal valor) {
        NumberFormat f = NumberFormat.getIntegerInstance(CO);
        return "$" + f.format(valor.setScale(0, RoundingMode.HALF_UP));
    }

    /** 2026-11 -> "noviembre de 2026" */
    public static String mes(YearMonth mes) {
        return mes.getMonth().getDisplayName(TextStyle.FULL, CO) + " de " + mes.getYear();
    }

    /** Porcentaje entero de parte sobre total (0 si el total es 0). */
    public static int porcentaje(BigDecimal parte, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return 0;
        }
        return parte.multiply(BigDecimal.valueOf(100)).divide(total, 0, RoundingMode.HALF_UP).intValue();
    }

    /** Variación porcentual de anterior a actual; null si no hay base para comparar. */
    public static Integer variacion(BigDecimal actual, BigDecimal anterior) {
        if (anterior == null || anterior.signum() == 0) {
            return null;
        }
        return actual.subtract(anterior).multiply(BigDecimal.valueOf(100))
                .divide(anterior, 0, RoundingMode.HALF_UP).intValue();
    }
}
