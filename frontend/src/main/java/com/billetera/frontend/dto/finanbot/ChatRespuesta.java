package com.billetera.frontend.dto.finanbot;

import java.util.List;

/** Respuesta de POST /api/analisis/chat. Se guarda en la sesión para mostrar la conversación. */
public record ChatRespuesta(
        String pregunta,
        String intencion,
        String respuesta,
        List<String> detalles,
        String periodo,
        List<String> preguntasSugeridas) {
}
