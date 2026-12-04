package com.billetera.frontend.web;

import org.springframework.stereotype.Component;

import java.util.Map;

/** Ayudas para las vistas. En Thymeleaf se usa así: ${@ui.icono('Transporte')} */
@Component("ui")
public class Ui {

    private static final Map<String, String> ICONOS = Map.of(
            "Alimentación", "🍽️", "Transporte", "🚕", "Servicios", "💡", "Entretenimiento", "🎬",
            "Salud", "💊", "Compras", "🛍️", "Transferencias", "🔁", "Ingresos", "💰", "Otros", "📦");

    private static final Map<String, String> COLORES = Map.of(
            "ANDINO", "#1e88f5", "PACIFICO", "#00b39f", "COOPERA", "#8d5b3e");

    public String icono(String categoria) {
        return ICONOS.getOrDefault(categoria, "📦");
    }

    public String colorBanco(String codigo) {
        return COLORES.getOrDefault(codigo, "#6b7280");
    }
}
