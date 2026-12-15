package com.billetera.analisis.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Dinero que el titular aparta para una meta. */
public record AbonoRequest(
        @NotNull(message = "El monto del abono es obligatorio")
        @DecimalMin(value = "1", message = "El abono debe ser mayor a 0") BigDecimal monto) {
}
