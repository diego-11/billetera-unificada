package com.billetera.analisis.cliente;

/** Titular tal como lo entrega agregador-service (solo los campos que FinanBot necesita). */
public record TitularDto(Long id, Long usuarioId, String nombre) {
}
