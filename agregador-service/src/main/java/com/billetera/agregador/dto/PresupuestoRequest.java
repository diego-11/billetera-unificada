package com.billetera.agregador.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record PresupuestoRequest(
        @NotNull(message = "El titular es obligatorio") Long titularId,
        @NotBlank(message = "La categoría es obligatoria") String categoria,
        @NotBlank(message = "El mes es obligatorio")
        @Pattern(regexp = "\\d{4}-\\d{2}", message = "El mes debe tener formato yyyy-MM") String mes,
        @NotNull(message = "El monto límite es obligatorio")
        @DecimalMin(value = "1", message = "El monto límite debe ser mayor a 0") BigDecimal montoLimite) {
}
