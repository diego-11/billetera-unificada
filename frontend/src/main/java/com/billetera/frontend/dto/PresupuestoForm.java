package com.billetera.frontend.dto;

import java.math.BigDecimal;

public class PresupuestoForm {

    private Long id;
    private String categoria;
    private String mes;
    private BigDecimal montoLimite;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    public BigDecimal getMontoLimite() { return montoLimite; }
    public void setMontoLimite(BigDecimal montoLimite) { this.montoLimite = montoLimite; }
}
