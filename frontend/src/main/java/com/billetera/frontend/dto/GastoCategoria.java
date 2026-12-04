package com.billetera.frontend.dto;

import java.math.BigDecimal;

public class GastoCategoria {

    private String categoria;
    private BigDecimal total;
    private int porcentaje;

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }
}
