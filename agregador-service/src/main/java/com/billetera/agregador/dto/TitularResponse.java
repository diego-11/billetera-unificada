package com.billetera.agregador.dto;

import com.billetera.agregador.entity.Titular;

public record TitularResponse(Long id, Long usuarioId, String nombre, String documento, String email) {

    public static TitularResponse de(Titular t) {
        return new TitularResponse(t.getId(), t.getUsuarioId(), t.getNombre(), t.getDocumento(), t.getEmail());
    }
}
