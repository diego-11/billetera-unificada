package com.billetera.agregador.dto;

import java.math.BigDecimal;

public record GastoCategoria(String categoria, BigDecimal total, int porcentaje) {
}
