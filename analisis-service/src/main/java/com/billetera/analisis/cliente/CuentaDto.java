package com.billetera.analisis.cliente;

import java.math.BigDecimal;

/** Cuenta vinculada con su último saldo conocido. */
public record CuentaDto(Long id, String bancoNombre, String numeroEnmascarado, String alias, BigDecimal saldo) {
}
