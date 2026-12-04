package com.billetera.agregador.dto;

import com.billetera.agregador.entity.FormatoApi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BancoRequest(
        @NotBlank(message = "El código es obligatorio") @Size(max = 20) String codigo,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
        @NotBlank(message = "La URL de la API es obligatoria") @Size(max = 150) String urlApi,
        @NotNull(message = "El formato de la API es obligatorio (A, B o C)") FormatoApi formato,
        Boolean activo) {
}
