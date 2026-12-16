package com.billetera.analisis.dto;

import java.util.List;

/**
 * Respuesta de FinanBot.
 * intencion: qué entendió FinanBot (GASTO_MAYOR, COMPARAR, AHORRO, ...), útil para mostrar o depurar.
 * periodo: periodo de los datos usados, para que la respuesta siempre diga de dónde salen las cifras.
 */
public record ChatResponse(
        String pregunta,
        String intencion,
        String respuesta,
        List<String> detalles,
        String periodo,
        List<String> preguntasSugeridas) {
}
