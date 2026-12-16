package com.billetera.analisis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Pregunta que el titular le hace a FinanBot. */
public record ChatRequest(
        @NotNull(message = "El titular es obligatorio") Long titularId,
        @NotBlank(message = "Escribe una pregunta")
        @Size(max = 300, message = "La pregunta puede tener máximo 300 caracteres") String pregunta) {
}
