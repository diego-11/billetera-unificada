package com.billetera.agregador.controller;

import com.billetera.agregador.dto.ResultadoSincronizacion;
import com.billetera.agregador.dto.ResumenResponse;
import com.billetera.agregador.dto.TitularRequest;
import com.billetera.agregador.dto.TitularResponse;
import com.billetera.agregador.service.CuentaService;
import com.billetera.agregador.service.ResumenService;
import com.billetera.agregador.service.TitularService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/titulares")
public class TitularController {

    private final TitularService service;
    private final ResumenService resumenService;
    private final CuentaService cuentaService;

    public TitularController(TitularService service, ResumenService resumenService, CuentaService cuentaService) {
        this.service = service;
        this.resumenService = resumenService;
        this.cuentaService = cuentaService;
    }

    @GetMapping
    public List<TitularResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TitularResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/usuario/{usuarioId}")
    public TitularResponse buscarPorUsuario(@PathVariable Long usuarioId) {
        return service.buscarPorUsuario(usuarioId);
    }

    @PostMapping
    public ResponseEntity<TitularResponse> crear(@Valid @RequestBody TitularRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public TitularResponse actualizar(@PathVariable Long id, @Valid @RequestBody TitularRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Tablero: saldo consolidado, gastos del mes, presupuestos y alertas. */
    @GetMapping("/{id}/resumen")
    public ResumenResponse resumen(@PathVariable Long id) {
        return resumenService.resumen(id);
    }

    /** Sincroniza todas las cuentas del titular con sus bancos. */
    @PostMapping("/{id}/sincronizar")
    public List<ResultadoSincronizacion> sincronizar(@PathVariable Long id) {
        return cuentaService.sincronizarTitular(id);
    }
}
