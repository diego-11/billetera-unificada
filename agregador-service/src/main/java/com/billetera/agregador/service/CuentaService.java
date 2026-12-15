package com.billetera.agregador.service;

import com.billetera.agregador.dto.ActualizarCuentaRequest;
import com.billetera.agregador.dto.CuentaResponse;
import com.billetera.agregador.dto.ResultadoSincronizacion;
import com.billetera.agregador.dto.VincularCuentaRequest;
import com.billetera.agregador.entity.Banco;
import com.billetera.agregador.entity.CuentaVinculada;
import com.billetera.agregador.entity.Movimiento;
import com.billetera.agregador.entity.Titular;
import com.billetera.agregador.integracion.CuentaExterna;
import com.billetera.agregador.integracion.IntegracionBancaria;
import com.billetera.agregador.integracion.MovimientoExterno;
import com.billetera.agregador.integracion.ResultadoConsulta;
import com.billetera.agregador.repository.CuentaVinculadaRepository;
import com.billetera.agregador.repository.MovimientoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CuentaService {

    private final CuentaVinculadaRepository repository;
    private final MovimientoRepository movimientoRepository;
    private final TitularService titularService;
    private final BancoService bancoService;
    private final IntegracionBancaria integracion;
    private final Categorizador categorizador;

    public CuentaService(CuentaVinculadaRepository repository, MovimientoRepository movimientoRepository,
                         TitularService titularService, BancoService bancoService,
                         IntegracionBancaria integracion, Categorizador categorizador) {
        this.repository = repository;
        this.movimientoRepository = movimientoRepository;
        this.titularService = titularService;
        this.bancoService = bancoService;
        this.integracion = integracion;
        this.categorizador = categorizador;
    }

    @Transactional(readOnly = true)
    public List<CuentaResponse> listar(Long titularId) {
        if (titularId != null) {
            titularService.obtener(titularId);
            return repository.findByTitularConBanco(titularId).stream().map(CuentaResponse::de).toList();
        }
        Long usuarioId = titularService.requerirUsuarioAutenticado();
        return repository.findAllConBanco().stream()
                .filter(c -> usuarioId.equals(c.getTitular().getUsuarioId()))
                .map(CuentaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuentaResponse buscar(Long id) {
        return CuentaResponse.de(obtener(id));
    }

    /**
     * Vincula una cuenta: exige consentimiento, verifica con el banco que la cuenta exista
     * y trae de una vez su saldo y movimientos.
     */
    @Transactional
    public CuentaResponse vincular(VincularCuentaRequest req) {
        if (!Boolean.TRUE.equals(req.consentimiento())) {
            throw ApiException.invalido("Debes autorizar la consulta de la cuenta para poder vincularla");
        }
        Titular titular = titularService.obtener(req.titularId());
        Banco banco = bancoService.obtener(req.bancoId());
        if (repository.existsByBancoIdAndNumeroCuenta(banco.getId(), req.numeroCuenta())) {
            throw ApiException.conflicto("La cuenta " + req.numeroCuenta() + " de " + banco.getNombre()
                    + " ya está vinculada");
        }

        ResultadoConsulta consulta = integracion.consultar(banco, req.numeroCuenta());
        switch (consulta.estado()) {
            case CUENTA_NO_ENCONTRADA -> throw ApiException.noEncontrado(
                    banco.getNombre() + " no reconoce la cuenta " + req.numeroCuenta());
            case NO_DISPONIBLE -> throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo verificar la cuenta: " + consulta.mensaje().replace(" Se muestran los últimos datos guardados.", "")
                            + " Intenta más tarde.");
            default -> { }
        }

        CuentaVinculada cuenta = new CuentaVinculada();
        cuenta.setTitular(titular);
        cuenta.setBanco(banco);
        cuenta.setNumeroCuenta(req.numeroCuenta());
        cuenta.setAlias(req.alias() == null || req.alias().isBlank() ? banco.getNombre() : req.alias().trim());
        cuenta.setConsentimiento(true);
        cuenta = repository.save(cuenta);
        aplicar(cuenta, consulta.cuenta());
        return CuentaResponse.de(cuenta);
    }

    @Transactional
    public CuentaResponse actualizar(Long id, ActualizarCuentaRequest req) {
        CuentaVinculada c = obtener(id);
        if (req.alias() != null && !req.alias().isBlank()) {
            c.setAlias(req.alias().trim());
        }
        return CuentaResponse.de(c);
    }

    /** Desvincular: borra la cuenta y sus movimientos importados (revoca el consentimiento). */
    @Transactional
    public void eliminar(Long id) {
        CuentaVinculada c = obtener(id);
        movimientoRepository.deleteByCuentaId(id);
        repository.delete(c);
    }

    @Transactional
    public ResultadoSincronizacion sincronizar(Long id) {
        return sincronizar(obtener(id));
    }

    /** Sincroniza todas las cuentas del titular. Si un banco falla, los demás siguen. */
    @Transactional
    public List<ResultadoSincronizacion> sincronizarTitular(Long titularId) {
        titularService.obtener(titularId);
        return repository.findByTitularConBanco(titularId).stream().map(this::sincronizar).toList();
    }

    private ResultadoSincronizacion sincronizar(CuentaVinculada c) {
        ResultadoConsulta consulta = integracion.consultar(c.getBanco(), c.getNumeroCuenta());
        int nuevos = consulta.estado() == ResultadoConsulta.Estado.OK ? aplicar(c, consulta.cuenta()) : 0;
        return new ResultadoSincronizacion(c.getId(), c.getBanco().getNombre(), c.getAlias(),
                consulta.estado().name(), nuevos, consulta.mensaje());
    }

    /** Actualiza saldo y guarda solo los movimientos que aún no existen. Devuelve cuántos fueron nuevos. */
    private int aplicar(CuentaVinculada cuenta, CuentaExterna datos) {
        cuenta.setSaldo(datos.saldo());
        cuenta.setTipoCuenta(datos.tipo());
        cuenta.setUltimaSincronizacion(LocalDateTime.now());

        Set<String> existentes = new HashSet<>(movimientoRepository.referenciasDeCuenta(cuenta.getId()));
        int nuevos = 0;
        for (MovimientoExterno ext : datos.movimientos()) {
            if (existentes.add(ext.referencia())) {
                Movimiento m = new Movimiento();
                m.setCuenta(cuenta);
                m.setReferenciaExterna(ext.referencia());
                m.setFecha(ext.fecha());
                m.setDescripcion(ext.descripcion());
                m.setMonto(ext.monto());
                m.setCategoria(categorizador.categorizar(ext.descripcion(), ext.monto()));
                movimientoRepository.save(m);
                nuevos++;
            }
        }
        return nuevos;
    }

    private CuentaVinculada obtener(Long id) {
        CuentaVinculada c = repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe la cuenta vinculada con id " + id));
        titularService.verificarPropietario(c.getTitular());
        return c;
    }
}
