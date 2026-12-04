package com.billetera.agregador.integracion;

import java.math.BigDecimal;
import java.util.List;

/** Formato COMÚN al que cada Adapter convierte la respuesta de su banco. */
public record CuentaExterna(String numero, String tipo, BigDecimal saldo, List<MovimientoExterno> movimientos) {
}
