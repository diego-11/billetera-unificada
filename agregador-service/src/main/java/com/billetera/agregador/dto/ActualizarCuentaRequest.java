package com.billetera.agregador.dto;

import jakarta.validation.constraints.Size;

public record ActualizarCuentaRequest(@Size(max = 50) String alias) {
}
