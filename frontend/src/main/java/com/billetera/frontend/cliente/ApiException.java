package com.billetera.frontend.cliente;

/** Error devuelto por la API (o de conexión), con un mensaje listo para mostrar al usuario. */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
