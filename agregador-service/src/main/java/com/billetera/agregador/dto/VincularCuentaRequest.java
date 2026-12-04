package com.billetera.agregador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VincularCuentaRequest(
        @NotNull(message = "El titular es obligatorio") Long titularId,
        @NotNull(message = "Debe seleccionar un banco") Long bancoId,
        @NotBlank(message = "El número de cuenta es obligatorio")
        @Pattern(regexp = "\\d{6,12}", message = "El número de cuenta debe tener entre 6 y 12 dígitos") String numeroCuenta,
        @Size(max = 50) String alias,
        @NotNull(message = "Debe autorizar la consulta de la cuenta") Boolean consentimiento) {
}
