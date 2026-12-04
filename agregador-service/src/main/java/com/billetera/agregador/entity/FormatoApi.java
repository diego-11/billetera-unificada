package com.billetera.agregador.entity;

/** Formato de la API de cada banco. Cada uno tiene su propio Adapter. */
public enum FormatoApi {
    A, // Banco Andino: REST en inglés, montos con signo
    B, // Banco Pacífico: snake_case, saldo como texto, fechas dd/MM/yyyy
    C  // CooperaCafé: valores en centavos y fechas como timestamp
}
