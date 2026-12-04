package com.billetera.agregador.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** TABLA C (relación): cuenta de un titular (FK titular_id) en un banco (FK banco_id). */
@Entity
@Table(name = "cuenta_vinculada",
        uniqueConstraints = @UniqueConstraint(name = "uk_banco_numero", columnNames = {"banco_id", "numero_cuenta"}))
public class CuentaVinculada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "titular_id", nullable = false)
    private Titular titular;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "banco_id", nullable = false)
    private Banco banco;

    @Column(name = "numero_cuenta", nullable = false, length = 20)
    private String numeroCuenta;

    @Column(name = "tipo_cuenta", length = 20)
    private String tipoCuenta;

    @Column(length = 50)
    private String alias;

    /** Último saldo conocido (se actualiza en cada sincronización). */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    /** El titular autorizó consultar esta cuenta (Open Finance requiere consentimiento). */
    @Column(nullable = false)
    private boolean consentimiento;

    @Column(name = "fecha_vinculacion", nullable = false)
    private LocalDateTime fechaVinculacion = LocalDateTime.now();

    @Column(name = "ultima_sincronizacion")
    private LocalDateTime ultimaSincronizacion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Titular getTitular() { return titular; }
    public void setTitular(Titular titular) { this.titular = titular; }
    public Banco getBanco() { return banco; }
    public void setBanco(Banco banco) { this.banco = banco; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }
    public String getTipoCuenta() { return tipoCuenta; }
    public void setTipoCuenta(String tipoCuenta) { this.tipoCuenta = tipoCuenta; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public boolean isConsentimiento() { return consentimiento; }
    public void setConsentimiento(boolean consentimiento) { this.consentimiento = consentimiento; }
    public LocalDateTime getFechaVinculacion() { return fechaVinculacion; }
    public void setFechaVinculacion(LocalDateTime fechaVinculacion) { this.fechaVinculacion = fechaVinculacion; }
    public LocalDateTime getUltimaSincronizacion() { return ultimaSincronizacion; }
    public void setUltimaSincronizacion(LocalDateTime ultimaSincronizacion) { this.ultimaSincronizacion = ultimaSincronizacion; }
}
