package com.billetera.agregador.controller;

import com.billetera.agregador.dto.ActualizarCuentaRequest;
import com.billetera.agregador.dto.CuentaResponse;
import com.billetera.agregador.dto.ResultadoSincronizacion;
import com.billetera.agregador.dto.VincularCuentaRequest;
import com.billetera.agregador.service.CuentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final CuentaService service;

    public CuentaController(CuentaService service) {
        this.service = service;
    }

    /** GET /api/cuentas?titularId=1 */
    @GetMapping
    public List<CuentaResponse> listar(@RequestParam(required = false) Long titularId) {
        return service.listar(titularId);
    }

    @GetMapping("/{id}")
    public CuentaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    /** Vincular: verifica la cuenta con el banco e importa sus movimientos. */
    @PostMapping
    public ResponseEntity<CuentaResponse> vincular(@Valid @RequestBody VincularCuentaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.vincular(req));
    }

    @PutMapping("/{id}")
    public CuentaResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarCuentaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desvincular(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sincronizar")
    public ResultadoSincronizacion sincronizar(@PathVariable Long id) {
        return service.sincronizar(id);
    }
}
