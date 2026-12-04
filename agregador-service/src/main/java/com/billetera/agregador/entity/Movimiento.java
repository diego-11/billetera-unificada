package com.billetera.agregador.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** TABLA E: movimiento importado desde un banco (FK cuenta_id). monto < 0 = gasto. */
@Entity
@Table(name = "movimiento",
        uniqueConstraints = @UniqueConstraint(name = "uk_cuenta_referencia",
                columnNames = {"cuenta_id", "referencia_externa"}),
        indexes = @Index(name = "idx_movimiento_fecha", columnList = "fecha"))
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private CuentaVinculada cuenta;

    /** Id del movimiento en el banco: evita importar el mismo movimiento dos veces. */
    @Column(name = "referencia_externa", nullable = false, length = 60)
    private String referenciaExterna;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 150)
    private String descripcion;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, length = 30)
    private String categoria;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CuentaVinculada getCuenta() { return cuenta; }
    public void setCuenta(CuentaVinculada cuenta) { this.cuenta = cuenta; }
    public String getReferenciaExterna() { return referenciaExterna; }
    public void setReferenciaExterna(String referenciaExterna) { this.referenciaExterna = referenciaExterna; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
