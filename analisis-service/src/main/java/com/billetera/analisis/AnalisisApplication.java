package com.billetera.analisis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * FinanBot: analiza los movimientos y presupuestos del titular para explicarle
 * en qué gasta, cómo cambió frente a otro periodo y cuánto podría ahorrar.
 * Consume agregador-service por su API REST; nunca entra a su base de datos.
 */
@SpringBootApplication
public class AnalisisApplication {
    public static void main(String[] args) {
        // Los contenedores usan UTC; los periodos ("este mes", "meses restantes") se calculan con la hora de Colombia
        TimeZone.setDefault(TimeZone.getTimeZone("America/Bogota"));
        SpringApplication.run(AnalisisApplication.class, args);
    }
}
