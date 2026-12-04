package com.billetera.agregador.dto;

import com.billetera.agregador.entity.Banco;
import com.billetera.agregador.entity.FormatoApi;

public record BancoResponse(Long id, String codigo, String nombre, String urlApi, FormatoApi formato, boolean activo) {

    public static BancoResponse de(Banco b) {
        return new BancoResponse(b.getId(), b.getCodigo(), b.getNombre(), b.getUrlApi(), b.getFormato(), b.isActivo());
    }
}
