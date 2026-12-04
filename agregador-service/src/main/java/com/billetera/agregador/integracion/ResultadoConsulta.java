package com.billetera.agregador.integracion;

/** Lo que devuelve IntegracionBancaria: datos, o el motivo por el que no se pudieron obtener. */
public record ResultadoConsulta(Estado estado, CuentaExterna cuenta, String mensaje) {

    public enum Estado { OK, CUENTA_NO_ENCONTRADA, NO_DISPONIBLE }

    public static ResultadoConsulta ok(CuentaExterna cuenta) {
        return new ResultadoConsulta(Estado.OK, cuenta, "Sincronizada correctamente");
    }

    public static ResultadoConsulta noEncontrada() {
        return new ResultadoConsulta(Estado.CUENTA_NO_ENCONTRADA, null, "El banco no reconoce ese número de cuenta");
    }

    public static ResultadoConsulta noDisponible(String mensaje) {
        return new ResultadoConsulta(Estado.NO_DISPONIBLE, null, mensaje);
    }
}
