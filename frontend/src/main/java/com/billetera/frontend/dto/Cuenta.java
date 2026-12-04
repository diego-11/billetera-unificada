package com.billetera.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuenta {

    private Long id;
    private Long titularId;
    private Long bancoId;
    private String bancoNombre;
    private String bancoCodigo;
    private String numeroCuenta;
    private String numeroEnmascarado;
    private String tipoCuenta;
    private String alias;
    private BigDecimal saldo;
    private LocalDateTime fechaVinculacion;
    private LocalDateTime ultimaSincronizacion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTitularId() { return titularId; }
    public void setTitularId(Long titularId) { this.titularId = titularId; }
    public Long getBancoId() { return bancoId; }
    public void setBancoId(Long bancoId) { this.bancoId = bancoId; }
    public String getBancoNombre() { return bancoNombre; }
    public void setBancoNombre(String bancoNombre) { this.bancoNombre = bancoNombre; }
    public String getBancoCodigo() { return bancoCodigo; }
    public void setBancoCodigo(String bancoCodigo) { this.bancoCodigo = bancoCodigo; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }
    public String getNumeroEnmascarado() { return numeroEnmascarado; }
    public void setNumeroEnmascarado(String numeroEnmascarado) { this.numeroEnmascarado = numeroEnmascarado; }
    public String getTipoCuenta() { return tipoCuenta; }
    public void setTipoCuenta(String tipoCuenta) { this.tipoCuenta = tipoCuenta; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public LocalDateTime getFechaVinculacion() { return fechaVinculacion; }
    public void setFechaVinculacion(LocalDateTime fechaVinculacion) { this.fechaVinculacion = fechaVinculacion; }
    public LocalDateTime getUltimaSincronizacion() { return ultimaSincronizacion; }
    public void setUltimaSincronizacion(LocalDateTime ultimaSincronizacion) { this.ultimaSincronizacion = ultimaSincronizacion; }
}
