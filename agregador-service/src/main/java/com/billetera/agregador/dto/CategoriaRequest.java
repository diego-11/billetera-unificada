package com.billetera.agregador.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequest(@NotBlank(message = "La categoría es obligatoria") String categoria) {
}
