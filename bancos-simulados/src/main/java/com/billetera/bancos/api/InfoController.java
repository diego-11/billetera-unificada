package com.billetera.bancos.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** GET /info: identifica qué banco simulado está corriendo en este contenedor. */
@RestController
public class InfoController {

    @Value("${banco.codigo}")
    private String codigo;
    @Value("${banco.nombre}")
    private String nombre;
    @Value("${banco.formato}")
    private String formato;

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of("codigo", codigo, "nombre", nombre, "formato", formato,
                "aviso", "Banco FICTICIO para fines académicos");
    }
}
