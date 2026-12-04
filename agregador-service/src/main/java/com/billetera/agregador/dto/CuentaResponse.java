package com.billetera.agregador.dto;

import com.billetera.agregador.entity.CuentaVinculada;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CuentaResponse(Long id, Long titularId, Long bancoId, String bancoNombre, String bancoCodigo,
                             String numeroCuenta, String numeroEnmascarado, String tipoCuenta, String alias,
                             BigDecimal saldo, LocalDateTime fechaVinculacion, LocalDateTime ultimaSincronizacion) {

    public static CuentaResponse de(CuentaVinculada c) {
        return new CuentaResponse(c.getId(), c.getTitular().getId(), c.getBanco().getId(), c.getBanco().getNombre(),
                c.getBanco().getCodigo(), c.getNumeroCuenta(), enmascarar(c.getNumeroCuenta()), c.getTipoCuenta(),
                c.getAlias(), c.getSaldo(), c.getFechaVinculacion(), c.getUltimaSincronizacion());
    }

    /** 4001234567 -> ******4567 */
    private static String enmascarar(String numero) {
        if (numero == null || numero.length() <= 4) {
            return numero;
        }
        return "*".repeat(numero.length() - 4) + numero.substring(numero.length() - 4);
    }
}
