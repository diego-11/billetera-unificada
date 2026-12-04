package com.billetera.frontend.dto;

import java.math.BigDecimal;

public class Presupuesto {

    private Long id;
    private Long titularId;
    private String categoria;
    private String mes;
    private BigDecimal montoLimite;
    private BigDecimal gastado;
    private int porcentaje;
    private boolean excedido;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTitularId() { return titularId; }
    public void setTitularId(Long titularId) { this.titularId = titularId; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    public BigDecimal getMontoLimite() { return montoLimite; }
    public void setMontoLimite(BigDecimal montoLimite) { this.montoLimite = montoLimite; }
    public BigDecimal getGastado() { return gastado; }
    public void setGastado(BigDecimal gastado) { this.gastado = gastado; }
    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }
    public boolean isExcedido() { return excedido; }
    public void setExcedido(boolean excedido) { this.excedido = excedido; }
}
