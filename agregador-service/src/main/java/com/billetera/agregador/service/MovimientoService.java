package com.billetera.agregador.service;

import com.billetera.agregador.dto.MovimientoResponse;
import com.billetera.agregador.entity.Movimiento;
import com.billetera.agregador.repository.MovimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

@Service
public class MovimientoService {

    private final MovimientoRepository repository;
    private final TitularService titularService;
    private final Categorizador categorizador;

    public MovimientoService(MovimientoRepository repository, TitularService titularService,
                             Categorizador categorizador) {
        this.repository = repository;
        this.titularService = titularService;
        this.categorizador = categorizador;
    }

    /** Movimientos unificados de todos los bancos, con filtros opcionales. */
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(Long titularId, Long cuentaId, String categoria, String mes, String tipo) {
        titularService.obtener(titularId);
        Stream<Movimiento> stream = repository.findByTitular(titularId).stream();
        if (cuentaId != null) {
            stream = stream.filter(m -> m.getCuenta().getId().equals(cuentaId));
        }
        if (categoria != null && !categoria.isBlank()) {
            stream = stream.filter(m -> m.getCategoria().equals(categoria));
        }
        if (mes != null && !mes.isBlank()) {
            YearMonth ym = YearMonth.parse(mes);
            stream = stream.filter(m -> YearMonth.from(m.getFecha()).equals(ym));
        }
        if ("EGRESO".equalsIgnoreCase(tipo)) {
            stream = stream.filter(m -> m.getMonto().signum() < 0);
        } else if ("INGRESO".equalsIgnoreCase(tipo)) {
            stream = stream.filter(m -> m.getMonto().signum() > 0);
        }
        return stream.map(MovimientoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponse buscar(Long id) {
        return MovimientoResponse.de(obtener(id));
    }

    /** El usuario puede corregir la categoría asignada automáticamente. */
    @Transactional
    public MovimientoResponse cambiarCategoria(Long id, String categoria) {
        if (!categorizador.esValida(categoria)) {
            throw ApiException.invalido("Categoría no válida: " + categoria);
        }
        Movimiento m = obtener(id);
        m.setCategoria(categoria);
        return MovimientoResponse.de(m);
    }

    private Movimiento obtener(Long id) {
        Movimiento m = repository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el movimiento con id " + id));
        titularService.verificarPropietario(m.getCuenta().getTitular());
        return m;
    }
}
