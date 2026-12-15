package com.billetera.agregador.service;

import com.billetera.agregador.dto.PresupuestoRequest;
import com.billetera.agregador.dto.PresupuestoResponse;
import com.billetera.agregador.entity.Presupuesto;
import com.billetera.agregador.repository.MovimientoRepository;
import com.billetera.agregador.repository.PresupuestoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PresupuestoService {

    private final PresupuestoRepository repository;
    private final MovimientoRepository movimientoRepository;
    private final TitularService titularService;
    private final Categorizador categorizador;

    public PresupuestoService(PresupuestoRepository repository, MovimientoRepository movimientoRepository,
                              TitularService titularService, Categorizador categorizador) {
        this.repository = repository;
        this.movimientoRepository = movimientoRepository;
        this.titularService = titularService;
        this.categorizador = categorizador;
    }

    /** mes null = todos los meses del titular. */
    @Transactional(readOnly = true)
    public List<PresupuestoResponse> listar(Long titularId, String mes) {
        titularService.obtener(titularId);
        List<Presupuesto> lista = mes == null || mes.isBlank()
                ? repository.findByTitularIdOrderByMesDescCategoriaAsc(titularId)
                : repository.findByTitularIdAndMesOrderByCategoriaAsc(titularId, mes);
        Map<String, Map<String, BigDecimal>> cache = new HashMap<>();
        return lista.stream()
                .map(p -> aResponse(p, cache.computeIfAbsent(p.getMes(), m -> gastosDelMes(titularId, m))))
                .toList();
    }

    @Transactional(readOnly = true)
    public PresupuestoResponse buscar(Long id) {
        Presupuesto p = obtener(id);
        return aResponse(p, gastosDelMes(p.getTitular().getId(), p.getMes()));
    }

    @Transactional
    public PresupuestoResponse crear(PresupuestoRequest req) {
        validar(req);
        if (repository.existsByTitularIdAndCategoriaAndMes(req.titularId(), req.categoria(), req.mes())) {
            throw ApiException.conflicto("Ya existe un presupuesto de " + req.categoria() + " para " + req.mes());
        }
        Presupuesto p = new Presupuesto();
        p.setTitular(titularService.obtener(req.titularId()));
        copiar(req, p);
        p = repository.save(p);
        return aResponse(p, gastosDelMes(req.titularId(), p.getMes()));
    }

    @Transactional
    public PresupuestoResponse actualizar(Long id, PresupuestoRequest req) {
        validar(req);
        Presupuesto p = obtener(id);
        Long titularId = p.getTitular().getId();
        if (repository.existsByTitularIdAndCategoriaAndMesAndIdNot(titularId, req.categoria(), req.mes(), id)) {
            throw ApiException.conflicto("Ya existe un presupuesto de " + req.categoria() + " para " + req.mes());
        }
        copiar(req, p);
        return aResponse(p, gastosDelMes(titularId, p.getMes()));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    /** Gastos (en positivo) por categoría para el mes yyyy-MM. */
    Map<String, BigDecimal> gastosDelMes(Long titularId, String mes) {
        YearMonth ym = YearMonth.parse(mes);
        Map<String, BigDecimal> gastos = new HashMap<>();
        for (Object[] fila : movimientoRepository.gastosPorCategoria(titularId, ym.atDay(1), ym.atEndOfMonth())) {
            gastos.put((String) fila[0], ((BigDecimal) fila[1]).negate());
        }
        return gastos;
    }

    PresupuestoResponse aResponse(Presupuesto p, Map<String, BigDecimal> gastos) {
        BigDecimal gastado = gastos.getOrDefault(p.getCategoria(), BigDecimal.ZERO);
        int porcentaje = p.getMontoLimite().signum() == 0 ? 0
                : gastado.multiply(BigDecimal.valueOf(100)).divide(p.getMontoLimite(), 0, RoundingMode.HALF_UP).intValue();
        return new PresupuestoResponse(p.getId(), p.getTitular().getId(), p.getCategoria(), p.getMes(),
                p.getMontoLimite(), gastado, porcentaje, gastado.compareTo(p.getMontoLimite()) > 0);
    }

    private void validar(PresupuestoRequest req) {
        if (!categorizador.esValida(req.categoria()) || Categorizador.INGRESOS.equals(req.categoria())) {
            throw ApiException.invalido("Categoría no válida: " + req.categoria());
        }
        try {
            YearMonth.parse(req.mes());
        } catch (Exception e) {
            throw ApiException.invalido("El mes debe tener formato yyyy-MM");
        }
    }

    private void copiar(PresupuestoRequest req, Presupuesto p) {
        p.setCategoria(req.categoria());
        p.setMes(req.mes());
        p.setMontoLimite(req.montoLimite());
    }

    private Presupuesto obtener(Long id) {
        Presupuesto p = repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el presupuesto con id " + id));
        titularService.verificarPropietario(p.getTitular());
        return p;
    }
}
