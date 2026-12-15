package com.billetera.agregador.service;

import com.billetera.agregador.dto.TitularRequest;
import com.billetera.agregador.dto.TitularResponse;
import com.billetera.agregador.entity.Titular;
import com.billetera.agregador.repository.CuentaVinculadaRepository;
import com.billetera.agregador.repository.PresupuestoRepository;
import com.billetera.agregador.repository.TitularRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Service
public class TitularService {

    public static final String HEADER_USUARIO_ID = "X-Usuario-Id";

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
        Long usuarioAutenticado = requerirUsuarioAutenticado();
        return repository.findByUsuarioId(usuarioAutenticado).map(TitularResponse::de).stream().toList();
    }

    @Transactional(readOnly = true)
    public TitularResponse buscar(Long id) {
        return TitularResponse.de(obtener(id));
    }

    @Transactional(readOnly = true)
    public TitularResponse buscarPorUsuario(Long usuarioId) {
        verificarUsuario(usuarioId);
        return repository.findByUsuarioId(usuarioId).map(TitularResponse::de)
                .orElseThrow(() -> ApiException.noEncontrado("El usuario " + usuarioId + " aún no tiene perfil financiero"));
    }

    @Transactional
    public TitularResponse crear(TitularRequest req) {
        verificarUsuario(req.usuarioId());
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
        Titular t = repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el titular con id " + id));
        verificarPropietario(t);
        return t;
    }

    public void verificarPropietario(Titular titular) {
        verificarUsuario(titular.getUsuarioId());
    }

    public void verificarUsuario(Long usuarioId) {
        Long usuarioAutenticado = requerirUsuarioAutenticado();
        if (!usuarioAutenticado.equals(usuarioId)) {
            throw ApiException.prohibido("No tienes permiso para acceder a este titular");
        }
    }

    public Long requerirUsuarioAutenticado() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            throw ApiException.prohibido("No se pudo identificar al usuario autenticado");
        }
        String header = attrs.getRequest().getHeader(HEADER_USUARIO_ID);
        if (header == null || header.isBlank()) {
            throw ApiException.prohibido("Falta la cabecera " + HEADER_USUARIO_ID);
        }
        try {
            return Long.parseLong(header.trim());
        } catch (NumberFormatException e) {
            throw ApiException.prohibido("Cabecera " + HEADER_USUARIO_ID + " inválida");
        }
    }

    private void copiar(TitularRequest req, Titular t) {
        t.setNombre(req.nombre().trim());
        t.setDocumento(req.documento());
        t.setEmail(req.email());
    }
}
