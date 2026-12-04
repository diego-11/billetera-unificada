package com.billetera.agregador.integracion;

import com.billetera.agregador.entity.FormatoApi;

/**
 * Patrón ADAPTER: cada banco expone una API distinta; cada implementación
 * traduce su formato al modelo común (CuentaExterna / MovimientoExterno).
 * Para agregar un banco nuevo con otro formato basta con crear otro Adapter.
 */
public interface BancoAdapter {

    FormatoApi formato();

    /**
     * Consulta la cuenta y sus movimientos.
     * Lanza HttpClientErrorException.NotFound si el banco no reconoce la cuenta.
     */
    CuentaExterna consultar(String urlBase, String numeroCuenta);
}
