package com.billetera.analisis.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Meta de ahorro que el titular decide establecer (ej: "Viaje de vacaciones", $2.000.000 para junio).
 * Vive en db_analisis: es información propia de FinanBot, no de los bancos.
 */
@Entity
@Table(name = "meta_ahorro", indexes = @Index(name = "idx_meta_titular", columnList = "titular_id"))
public class MetaAhorro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id del titular en agregador-service (otro microservicio, por eso NO es FK). */
    @Column(name = "titular_id", nullable = false)
    private Long titularId;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(name = "monto_objetivo", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoObjetivo;

    /** Lo que el titular ya ha apartado para esta meta. */
    @Column(name = "monto_ahorrado", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoAhorrado = BigDecimal.ZERO;

    /** Fecha para la que quiere cumplir la meta (opcional). */
    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTitularId() { return titularId; }
    public void setTitularId(Long titularId) { this.titularId = titularId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getMontoObjetivo() { return montoObjetivo; }
    public void setMontoObjetivo(BigDecimal montoObjetivo) { this.montoObjetivo = montoObjetivo; }
    public BigDecimal getMontoAhorrado() { return montoAhorrado; }
    public void setMontoAhorrado(BigDecimal montoAhorrado) { this.montoAhorrado = montoAhorrado; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
