package com.billetera.agregador.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** TABLA D: presupuesto mensual por categoría de un titular (FK titular_id). */
@Entity
@Table(name = "presupuesto",
        uniqueConstraints = @UniqueConstraint(name = "uk_titular_categoria_mes",
                columnNames = {"titular_id", "categoria", "mes"}))
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "titular_id", nullable = false)
    private Titular titular;

    @Column(nullable = false, length = 30)
    private String categoria;

    /** Mes en formato yyyy-MM, ej: 2026-12 */
    @Column(nullable = false, length = 7)
    private String mes;

    @Column(name = "monto_limite", nullable = false, precision = 15, scale = 2)
    private BigDecimal montoLimite;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Titular getTitular() { return titular; }
    public void setTitular(Titular titular) { this.titular = titular; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }
    public BigDecimal getMontoLimite() { return montoLimite; }
    public void setMontoLimite(BigDecimal montoLimite) { this.montoLimite = montoLimite; }
}
