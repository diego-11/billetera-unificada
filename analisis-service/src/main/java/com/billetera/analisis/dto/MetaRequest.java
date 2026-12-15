package com.billetera.analisis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos para crear o actualizar una meta. montoAhorrado y fechaLimite son opcionales. */
public record MetaRequest(
        @NotNull(message = "El titular es obligatorio") Long titularId,
        @NotBlank(message = "El nombre de la meta es obligatorio")
        @Size(max = 80, message = "El nombre puede tener máximo 80 caracteres") String nombre,
        @NotNull(message = "El monto objetivo es obligatorio")
        @DecimalMin(value = "1", message = "El monto objetivo debe ser mayor a 0") BigDecimal montoObjetivo,
        @DecimalMin(value = "0", message = "El monto ahorrado no puede ser negativo") BigDecimal montoAhorrado,
        LocalDate fechaLimite) {
}
