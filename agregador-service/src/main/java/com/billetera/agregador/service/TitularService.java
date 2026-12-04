package com.billetera.agregador.service;

import com.billetera.agregador.dto.TitularRequest;
import com.billetera.agregador.dto.TitularResponse;
import com.billetera.agregador.entity.Titular;
import com.billetera.agregador.repository.CuentaVinculadaRepository;
import com.billetera.agregador.repository.PresupuestoRepository;
import com.billetera.agregador.repository.TitularRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TitularService {

    private final TitularRepository repository;
    private final CuentaVinculadaRepository cuentaRepository;
    private final PresupuestoRepository presupuestoRepository;

    public TitularService(TitularRepository repository, CuentaVinculadaRepository cuentaRepository,
                          PresupuestoRepository presupuestoRepository) {
        this.repository = repository;
        this.cuentaRepository = cuentaRepository;
        this.presupuestoRepository = presupuestoRepository;
    }

    @Transactional(readOnly = true)
    public List<TitularResponse> listar() {
        return repository.findAll().stream().map(TitularResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TitularResponse buscar(Long id) {
        return TitularResponse.de(obtener(id));
    }

    @Transactional(readOnly = true)
    public TitularResponse buscarPorUsuario(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId).map(TitularResponse::de)
                .orElseThrow(() -> ApiException.noEncontrado("El usuario " + usuarioId + " aún no tiene perfil financiero"));
    }

    @Transactional
    public TitularResponse crear(TitularRequest req) {
        if (repository.existsByUsuarioId(req.usuarioId())) {
            throw ApiException.conflicto("El usuario " + req.usuarioId() + " ya tiene un perfil financiero");
        }
        Titular t = new Titular();
        t.setUsuarioId(req.usuarioId());
        copiar(req, t);
        return TitularResponse.de(repository.save(t));
    }

    @Transactional
    public TitularResponse actualizar(Long id, TitularRequest req) {
        Titular t = obtener(id);
        copiar(req, t);
        return TitularResponse.de(t);
    }

    @Transactional
    public void eliminar(Long id) {
        Titular t = obtener(id);
        if (cuentaRepository.existsByTitularId(id)) {
            throw ApiException.conflicto("No se puede eliminar el titular porque tiene cuentas vinculadas. "
                    + "Desvincúlalas primero.");
        }
        presupuestoRepository.deleteByTitularId(id);
        repository.delete(t);
    }

    Titular obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el titular con id " + id));
    }

    private void copiar(TitularRequest req, Titular t) {
        t.setNombre(req.nombre().trim());
        t.setDocumento(req.documento());
        t.setEmail(req.email());
    }
}
