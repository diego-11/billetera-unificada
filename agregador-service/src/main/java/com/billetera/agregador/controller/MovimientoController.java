package com.billetera.agregador.controller;

import com.billetera.agregador.dto.CategoriaRequest;
import com.billetera.agregador.dto.MovimientoResponse;
import com.billetera.agregador.service.Categorizador;
import com.billetera.agregador.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MovimientoController {

    private final MovimientoService service;
    private final Categorizador categorizador;

    public MovimientoController(MovimientoService service, Categorizador categorizador) {
        this.service = service;
        this.categorizador = categorizador;
    }

    /** GET /api/movimientos?titularId=1&cuentaId=&categoria=&mes=2026-12&tipo=EGRESO */
    @GetMapping("/movimientos")
    public List<MovimientoResponse> listar(@RequestParam Long titularId,
                                           @RequestParam(required = false) Long cuentaId,
                                           @RequestParam(required = false) String categoria,
                                           @RequestParam(required = false) String mes,
                                           @RequestParam(required = false) String tipo) {
        return service.listar(titularId, cuentaId, categoria, mes, tipo);
    }

    @GetMapping("/movimientos/{id}")
    public MovimientoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/movimientos/{id}/categoria")
    public MovimientoResponse cambiarCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return service.cambiarCategoria(id, req.categoria());
    }

    @GetMapping("/categorias")
    public List<String> categorias() {
        return categorizador.categorias();
    }
}
