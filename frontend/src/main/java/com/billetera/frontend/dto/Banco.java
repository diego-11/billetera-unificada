package com.billetera.frontend.dto;


public class Banco {

    private Long id;
    private String codigo;
    private String nombre;
    private String urlApi;
    private String formato;
    private boolean activo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getUrlApi() { return urlApi; }
    public void setUrlApi(String urlApi) { this.urlApi = urlApi; }
    public String getFormato() { return formato; }
    public void setFormato(String formato) { this.formato = formato; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
