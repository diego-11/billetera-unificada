package com.billetera.agregador.service;

import com.billetera.agregador.dto.*;
import com.billetera.agregador.entity.Titular;
import com.billetera.agregador.repository.CuentaVinculadaRepository;
import com.billetera.agregador.repository.MovimientoRepository;
import com.billetera.agregador.repository.PresupuestoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Arma el tablero principal: saldo consolidado, gastos del mes, presupuestos y alertas. */
@Service
public class ResumenService {

    private final TitularService titularService;
    private final CuentaVinculadaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final PresupuestoService presupuestoService;

    public ResumenService(TitularService titularService, CuentaVinculadaRepository cuentaRepository,
                          MovimientoRepository movimientoRepository, PresupuestoRepository presupuestoRepository,
                          PresupuestoService presupuestoService) {
        this.titularService = titularService;
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.presupuestoService = presupuestoService;
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen(Long titularId) {
        Titular titular = titularService.obtener(titularId);
        YearMonth mes = YearMonth.now();
        String mesTexto = mes.toString();

        List<CuentaResponse> cuentas = cuentaRepository.findByTitularConBanco(titularId).stream()
                .map(CuentaResponse::de).toList();
        BigDecimal saldoTotal = cuentas.stream().map(CuentaResponse::saldo).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> gastos = presupuestoService.gastosDelMes(titularId, mesTexto);
        BigDecimal totalGastos = gastos.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        List<GastoCategoria> porCategoria = gastos.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .map(e -> new GastoCategoria(e.getKey(), e.getValue(), porcentaje(e.getValue(), totalGastos)))
                .toList();
        BigDecimal ingresos = movimientoRepository.ingresos(titularId, mes.atDay(1), mes.atEndOfMonth());

        List<PresupuestoResponse> presupuestos = presupuestoRepository
                .findByTitularIdAndMesOrderByCategoriaAsc(titularId, mesTexto).stream()
                .map(p -> presupuestoService.aResponse(p, gastos))
                .sorted(Comparator.comparingInt(PresupuestoResponse::porcentaje).reversed())
                .toList();

        List<String> alertas = new ArrayList<>();
        NumberFormat pesos = NumberFormat.getIntegerInstance(Locale.of("es", "CO"));
        for (PresupuestoResponse p : presupuestos) {
            if (p.excedido()) {
                alertas.add("Superaste el presupuesto de " + p.categoria() + ": llevas $"
                        + pesos.format(p.gastado()) + " de $" + pesos.format(p.montoLimite())
                        + " (" + p.porcentaje() + "%)");
            } else if (p.porcentaje() >= 80) {
                alertas.add("Atención: ya usaste el " + p.porcentaje() + "% del presupuesto de " + p.categoria());
            }
        }

        List<MovimientoResponse> ultimos = movimientoRepository.findByTitular(titularId).stream()
                .limit(8).map(MovimientoResponse::de).toList();

        return new ResumenResponse(titularId, titular.getNombre(), mesTexto, saldoTotal, cuentas.size(), cuentas,
                totalGastos, ingresos, porCategoria, presupuestos, alertas, ultimos);
    }

    private static int porcentaje(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return 0;
        }
        return parte.multiply(BigDecimal.valueOf(100)).divide(total, 0, RoundingMode.HALF_UP).intValue();
    }
}
