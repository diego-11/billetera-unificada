package com.billetera.frontend.dto.finanbot;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Formulario para crear o editar una meta de ahorro. */
public class MetaForm {

    private Long id;
    private String nombre;
    private BigDecimal montoObjetivo;
    private BigDecimal montoAhorrado;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaLimite;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getMontoObjetivo() { return montoObjetivo; }
    public void setMontoObjetivo(BigDecimal montoObjetivo) { this.montoObjetivo = montoObjetivo; }
    public BigDecimal getMontoAhorrado() { return montoAhorrado; }
    public void setMontoAhorrado(BigDecimal montoAhorrado) { this.montoAhorrado = montoAhorrado; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }
}
