package com.billetera.agregador.service;

import com.billetera.agregador.dto.BancoRequest;
import com.billetera.agregador.dto.BancoResponse;
import com.billetera.agregador.entity.Banco;
import com.billetera.agregador.repository.BancoRepository;
import com.billetera.agregador.repository.CuentaVinculadaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BancoService {

    private final BancoRepository repository;
    private final CuentaVinculadaRepository cuentaRepository;

    public BancoService(BancoRepository repository, CuentaVinculadaRepository cuentaRepository) {
        this.repository = repository;
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional(readOnly = true)
    public List<BancoResponse> listar() {
        return repository.findAllByOrderByNombreAsc().stream().map(BancoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public BancoResponse buscar(Long id) {
        return BancoResponse.de(obtener(id));
    }

    @Transactional
    public BancoResponse crear(BancoRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw ApiException.conflicto("Ya existe un banco con el código " + codigo);
        }
        Banco b = new Banco();
        copiar(req, b, codigo);
        return BancoResponse.de(repository.save(b));
    }

    @Transactional
    public BancoResponse actualizar(Long id, BancoRequest req) {
        Banco b = obtener(id);
        String codigo = req.codigo().trim().toUpperCase();
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw ApiException.conflicto("Ya existe un banco con el código " + codigo);
        }
        copiar(req, b, codigo);
        return BancoResponse.de(b);
    }

    @Transactional
    public void eliminar(Long id) {
        Banco b = obtener(id);
        if (cuentaRepository.existsByBancoId(id)) {
            throw ApiException.conflicto("No se puede eliminar " + b.getNombre()
                    + " porque tiene cuentas vinculadas. Puedes desactivarlo en su lugar.");
        }
        repository.delete(b);
    }

    Banco obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el banco con id " + id));
    }

    private void copiar(BancoRequest req, Banco b, String codigo) {
        b.setCodigo(codigo);
        b.setNombre(req.nombre().trim());
        b.setUrlApi(req.urlApi().trim());
        b.setFormato(req.formato());
        b.setActivo(req.activo() == null || req.activo());
    }
}
