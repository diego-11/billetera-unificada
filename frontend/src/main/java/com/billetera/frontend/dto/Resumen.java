package com.billetera.frontend.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Resumen {

    private Long titularId;
    private String nombre;
    private String mes;
    private BigDecimal saldoTotal;
    private int totalCuentas;
    private List<Cuenta> cuentas = new ArrayList<>();
    private BigDecimal gastosMes;
    private BigDecimal ingresosMes;
    private List<GastoCategoria> gastosPorCategoria = new ArrayList<>();
    private List<Presupuesto> presupuestos = new ArrayList<>();
    private List<String> alertas = new ArrayList<>();
    private List<Movimiento> ultimosMovimientos = new ArrayList<>();

    public Long getTitularId() { return titularId; }
    public void setTitularId(Long titularId) { this.titularId = titularId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    public BigDecimal getSaldoTotal() { return saldoTotal; }
    public void setSaldoTotal(BigDecimal saldoTotal) { this.saldoTotal = saldoTotal; }
    public int getTotalCuentas() { return totalCuentas; }
    public void setTotalCuentas(int totalCuentas) { this.totalCuentas = totalCuentas; }
    public List<Cuenta> getCuentas() { return cuentas; }
    public void setCuentas(List<Cuenta> cuentas) { this.cuentas = cuentas; }
    public BigDecimal getGastosMes() { return gastosMes; }
    public void setGastosMes(BigDecimal gastosMes) { this.gastosMes = gastosMes; }
    public BigDecimal getIngresosMes() { return ingresosMes; }
    public void setIngresosMes(BigDecimal ingresosMes) { this.ingresosMes = ingresosMes; }
    public List<GastoCategoria> getGastosPorCategoria() { return gastosPorCategoria; }
    public void setGastosPorCategoria(List<GastoCategoria> gastosPorCategoria) { this.gastosPorCategoria = gastosPorCategoria; }
    public List<Presupuesto> getPresupuestos() { return presupuestos; }
    public void setPresupuestos(List<Presupuesto> presupuestos) { this.presupuestos = presupuestos; }
    public List<String> getAlertas() { return alertas; }
    public void setAlertas(List<String> alertas) { this.alertas = alertas; }
    public List<Movimiento> getUltimosMovimientos() { return ultimosMovimientos; }
    public void setUltimosMovimientos(List<Movimiento> ultimosMovimientos) { this.ultimosMovimientos = ultimosMovimientos; }
}
