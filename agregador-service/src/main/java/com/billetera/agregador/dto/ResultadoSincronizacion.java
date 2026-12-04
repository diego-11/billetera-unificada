package com.billetera.agregador.dto;

/** Resultado de sincronizar una cuenta: OK, NO_DISPONIBLE o CUENTA_NO_ENCONTRADA. */
public record ResultadoSincronizacion(Long cuentaId, String bancoNombre, String cuenta, String estado,
                                      int movimientosNuevos, String mensaje) {
}
