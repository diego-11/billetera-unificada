package com.billetera.agregador.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/** TABLA A (principal): perfil financiero de un usuario. */
@Entity
@Table(name = "titular")
public class Titular {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id del usuario en usuarios-service (otro microservicio, por eso NO es FK). */
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 20)
    private String documento;

    @Column(length = 120)
    private String email;

    @OneToMany(mappedBy = "titular")
    private List<CuentaVinculada> cuentas = new ArrayList<>();

    @OneToMany(mappedBy = "titular")
    private List<Presupuesto> presupuestos = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<CuentaVinculada> getCuentas() { return cuentas; }
    public List<Presupuesto> getPresupuestos() { return presupuestos; }
}
