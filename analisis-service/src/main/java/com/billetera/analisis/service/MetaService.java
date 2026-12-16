package com.billetera.analisis.service;

import com.billetera.analisis.cliente.AgregadorClient;
import com.billetera.analisis.dto.AbonoRequest;
import com.billetera.analisis.dto.MetaRequest;
import com.billetera.analisis.dto.MetaResponse;
import com.billetera.analisis.entity.MetaAhorro;
import com.billetera.analisis.repository.MetaAhorroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class MetaService {

    private final MetaAhorroRepository repository;
    private final AgregadorClient agregador;

    public MetaService(MetaAhorroRepository repository, AgregadorClient agregador) {
        this.repository = repository;
        this.agregador = agregador;
    }

    @Transactional(readOnly = true)
    public List<MetaResponse> listar(Long titularId) {
        verificarTitular(titularId);
        return repository.findByTitularIdOrderByFechaCreacionDesc(titularId).stream().map(MetaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public MetaResponse buscar(Long id) {
        return MetaResponse.de(obtener(id));
    }

    @Transactional
    public MetaResponse crear(MetaRequest req) {
        validarFecha(req);
        verificarTitular(req.titularId());
        if (repository.existsByTitularIdAndNombreIgnoreCase(req.titularId(), req.nombre().trim())) {
            throw ApiException.conflicto("Ya tienes una meta llamada " + req.nombre().trim());
        }
        MetaAhorro m = new MetaAhorro();
        m.setTitularId(req.titularId());
        copiar(req, m);
        return MetaResponse.de(repository.save(m));
    }

    @Transactional
    public MetaResponse actualizar(Long id, MetaRequest req) {
        validarFecha(req);
        MetaAhorro m = obtener(id);
        if (repository.existsByTitularIdAndNombreIgnoreCaseAndIdNot(m.getTitularId(), req.nombre().trim(), id)) {
            throw ApiException.conflicto("Ya tienes una meta llamada " + req.nombre().trim());
        }
        copiar(req, m);
        return MetaResponse.de(m);
    }

    /** Suma dinero a lo ahorrado para la meta. */
    @Transactional
    public MetaResponse abonar(Long id, AbonoRequest req) {
        MetaAhorro m = obtener(id);
        m.setMontoAhorrado(m.getMontoAhorrado().add(req.monto()));
        return MetaResponse.de(m);
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    private void copiar(MetaRequest req, MetaAhorro m) {
        m.setNombre(req.nombre().trim());
        m.setMontoObjetivo(req.montoObjetivo());
        if (req.montoAhorrado() != null) {
            m.setMontoAhorrado(req.montoAhorrado());
        }
        m.setFechaLimite(req.fechaLimite());
    }

    private void validarFecha(MetaRequest req) {
        if (req.fechaLimite() != null && req.fechaLimite().isBefore(LocalDate.now())) {
            throw ApiException.invalido("La fecha límite no puede estar en el pasado");
        }
        if (req.montoAhorrado() != null && req.montoAhorrado().compareTo(BigDecimal.ZERO) < 0) {
            throw ApiException.invalido("El monto ahorrado no puede ser negativo");
        }
    }

    /**
     * El titular vive en agregador-service. Al consultarlo con el X-Usuario-Id que puso el gateway,
     * agregador confirma que exista (si no, 404) y que pertenezca al usuario autenticado (si no, 403).
     */
    private void verificarTitular(Long titularId) {
        agregador.titular(titularId);
    }

    /** Busca la meta y verifica que sea del usuario autenticado antes de devolverla. */
    private MetaAhorro obtener(Long id) {
        MetaAhorro m = repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe la meta de ahorro con id " + id));
        verificarTitular(m.getTitularId());
        return m;
    }
}
