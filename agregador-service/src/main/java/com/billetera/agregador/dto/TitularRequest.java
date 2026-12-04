package com.billetera.agregador.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TitularRequest(
        @NotNull(message = "El usuarioId es obligatorio") Long usuarioId,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @Size(max = 20) String documento,
        @Email(message = "El correo no es válido") String email) {
}
