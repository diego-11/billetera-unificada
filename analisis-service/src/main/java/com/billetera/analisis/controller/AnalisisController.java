package com.billetera.analisis.controller;

import com.billetera.analisis.dto.AnalisisGastosResponse;
import com.billetera.analisis.service.AnalistaGastosService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Análisis de FinanBot: /api/analisis */
@RestController
@RequestMapping("/api/analisis")
public class AnalisisController {

    private final AnalistaGastosService analista;

    public AnalisisController(AnalistaGastosService analista) {
        this.analista = analista;
    }

    /**
     * GET /api/analisis/gastos?titularId=1&mes=2026-12&comparar=2026-11
     * mes y comparar son opcionales: por defecto el mes actual frente al anterior.
     */
    @GetMapping("/gastos")
    public AnalisisGastosResponse gastos(@RequestParam Long titularId,
                                         @RequestParam(required = false) String mes,
                                         @RequestParam(required = false) String comparar) {
        return analista.analizar(titularId, mes, comparar);
    }
}
