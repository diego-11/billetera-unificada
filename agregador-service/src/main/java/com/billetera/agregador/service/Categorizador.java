package com.billetera.agregador.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Asigna una categoría a cada movimiento según palabras clave de su descripción. */
@Component
public class Categorizador {

    public static final String INGRESOS = "Ingresos";
    public static final String OTROS = "Otros";

    /** El orden importa: se usa la primera categoría cuya palabra clave aparezca. */
    private static final Map<String, List<String>> REGLAS = new LinkedHashMap<>();

    static {
        REGLAS.put("Alimentación", List.of("SUPERMERCADO", "TIENDA DE BARRIO", "RESTAURANTE", "DOMICILIO", "COMIDA", "PANADERIA"));
        REGLAS.put("Transporte", List.of("TAXI", "TRANSPORTE", "GASOLINA", "PEAJE", "PARQUEADERO"));
        REGLAS.put("Servicios", List.of("ENERGIA", "INTERNET", "AGUA", "GAS NATURAL", "CELULAR"));
        REGLAS.put("Entretenimiento", List.of("STREAMING", "CINE", "CONCIERTO", "VIDEOJUEGO"));
        REGLAS.put("Salud", List.of("DROGUERIA", "FARMACIA", "CLINICA", "MEDICO"));
        REGLAS.put("Compras", List.of("ROPA", "COMPRA EN LINEA", "ALMACEN"));
        REGLAS.put("Transferencias", List.of("TRANSFERENCIA ENVIADA"));
    }

    /** Lista de categorías válidas (para formularios y presupuestos). */
    public List<String> categorias() {
        List<String> lista = new java.util.ArrayList<>(REGLAS.keySet());
        lista.add(OTROS);
        lista.add(INGRESOS);
        return lista;
    }

    public boolean esValida(String categoria) {
        return categorias().contains(categoria);
    }

    public String categorizar(String descripcion, BigDecimal monto) {
        if (monto.signum() > 0) {
            return INGRESOS;
        }
        String texto = descripcion == null ? "" : descripcion.toUpperCase();
        for (Map.Entry<String, List<String>> regla : REGLAS.entrySet()) {
            if (regla.getValue().stream().anyMatch(texto::contains)) {
                return regla.getKey();
            }
        }
        return OTROS;
    }
}
