package com.billetera.analisis.controller;

import com.billetera.analisis.dto.AbonoRequest;
import com.billetera.analisis.dto.MetaRequest;
import com.billetera.analisis.dto.MetaResponse;
import com.billetera.analisis.service.MetaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de metas de ahorro: /api/metas */
@RestController
@RequestMapping("/api/metas")
public class MetaController {

    private final MetaService service;

    public MetaController(MetaService service) {
        this.service = service;
    }

    /** GET /api/metas?titularId=1 */
    @GetMapping
    public List<MetaResponse> listar(@RequestParam Long titularId) {
        return service.listar(titularId);
    }

    @GetMapping("/{id}")
    public MetaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<MetaResponse> crear(@Valid @RequestBody MetaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public MetaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MetaRequest req) {
        return service.actualizar(id, req);
    }

    /** POST /api/metas/{id}/abonos  {"monto": 50000} */
    @PostMapping("/{id}/abonos")
    public MetaResponse abonar(@PathVariable Long id, @Valid @RequestBody AbonoRequest req) {
        return service.abonar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
