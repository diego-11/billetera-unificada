package com.billetera.agregador.entity;

import jakarta.persistence.*;

/** TABLA B (principal): bancos disponibles para vincular cuentas. */
@Entity
@Table(name = "banco")
public class Banco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 80)
    private String nombre;

    /** URL base de la API del banco, ej: http://banco-andino:8083 */
    @Column(name = "url_api", nullable = false, length = 150)
    private String urlApi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private FormatoApi formato;

    @Column(nullable = false)
    private boolean activo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getUrlApi() { return urlApi; }
    public void setUrlApi(String urlApi) { this.urlApi = urlApi; }
    public FormatoApi getFormato() { return formato; }
    public void setFormato(FormatoApi formato) { this.formato = formato; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
