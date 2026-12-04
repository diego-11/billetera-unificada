package com.billetera.agregador.dto;

import com.billetera.agregador.entity.Movimiento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoResponse(Long id, Long cuentaId, String bancoNombre, String cuentaAlias, LocalDate fecha,
                                 String descripcion, BigDecimal monto, String tipo, String categoria) {

    public static MovimientoResponse de(Movimiento m) {
        return new MovimientoResponse(m.getId(), m.getCuenta().getId(), m.getCuenta().getBanco().getNombre(),
                m.getCuenta().getAlias(), m.getFecha(), m.getDescripcion(), m.getMonto(),
                m.getMonto().signum() < 0 ? "EGRESO" : "INGRESO", m.getCategoria());
    }
}
