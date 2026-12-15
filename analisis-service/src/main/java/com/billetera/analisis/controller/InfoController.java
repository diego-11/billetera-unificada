package com.billetera.analisis.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Permite comprobar que el servicio responde (directo o a través del gateway). */
@RestController
@RequestMapping("/api/analisis")
public class InfoController {

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "servicio", "analisis-service",
                "agente", "FinanBot",
                "descripcion", "Analista de gastos y asistente de presupuesto y ahorro");
    }
}
