package com.billetera.agregador.controller;

import com.billetera.agregador.dto.PresupuestoRequest;
import com.billetera.agregador.dto.PresupuestoResponse;
import com.billetera.agregador.service.PresupuestoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/presupuestos")
public class PresupuestoController {

    private final PresupuestoService service;

    public PresupuestoController(PresupuestoService service) {
        this.service = service;
    }

    /** GET /api/presupuestos?titularId=1&mes=2026-12 (mes opcional) */
    @GetMapping
    public List<PresupuestoResponse> listar(@RequestParam Long titularId, @RequestParam(required = false) String mes) {
        return service.listar(titularId, mes);
    }

    @GetMapping("/{id}")
    public PresupuestoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<PresupuestoResponse> crear(@Valid @RequestBody PresupuestoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public PresupuestoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PresupuestoRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
