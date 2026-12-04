package com.billetera.frontend.dto;


public class ResultadoSincronizacion {

    private Long cuentaId;
    private String bancoNombre;
    private String cuenta;
    private String estado;
    private int movimientosNuevos;
    private String mensaje;

    public Long getCuentaId() { return cuentaId; }
    public void setCuentaId(Long cuentaId) { this.cuentaId = cuentaId; }
    public String getBancoNombre() { return bancoNombre; }
    public void setBancoNombre(String bancoNombre) { this.bancoNombre = bancoNombre; }
    public String getCuenta() { return cuenta; }
    public void setCuenta(String cuenta) { this.cuenta = cuenta; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getMovimientosNuevos() { return movimientosNuevos; }
    public void setMovimientosNuevos(int movimientosNuevos) { this.movimientosNuevos = movimientosNuevos; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
