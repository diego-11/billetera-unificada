package com.billetera.frontend.dto;


public class VincularForm {

    private Long bancoId;
    private String numeroCuenta;
    private String alias;
    private boolean consentimiento;

    public Long getBancoId() { return bancoId; }
    public void setBancoId(Long bancoId) { this.bancoId = bancoId; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public boolean isConsentimiento() { return consentimiento; }
    public void setConsentimiento(boolean consentimiento) { this.consentimiento = consentimiento; }
}
