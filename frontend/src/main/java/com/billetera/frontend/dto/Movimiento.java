package com.billetera.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Movimiento {

    private Long id;
    private Long cuentaId;
    private String bancoNombre;
    private String cuentaAlias;
    private LocalDate fecha;
    private String descripcion;
    private BigDecimal monto;
    private String tipo;
    private String categoria;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCuentaId() { return cuentaId; }
    public void setCuentaId(Long cuentaId) { this.cuentaId = cuentaId; }
    public String getBancoNombre() { return bancoNombre; }
    public void setBancoNombre(String bancoNombre) { this.bancoNombre = bancoNombre; }
    public String getCuentaAlias() { return cuentaAlias; }
    public void setCuentaAlias(String cuentaAlias) { this.cuentaAlias = cuentaAlias; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
