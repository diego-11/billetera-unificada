package com.billetera.analisis.service;

import com.billetera.analisis.cliente.AgregadorClient;
import com.billetera.analisis.cliente.MovimientoDto;
import com.billetera.analisis.cliente.PresupuestoDto;
import com.billetera.analisis.dto.AsistenteAhorroResponse;
import com.billetera.analisis.dto.EstadoPresupuesto;
import com.billetera.analisis.dto.MetaResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Funcionalidad 2 de la propuesta: ASISTENTE DE PRESUPUESTO Y AHORRO.
 * Mide el gasto frente a los límites, alerta cuando se acerca o supera uno,
 * estima cuánto se podría ahorrar y sugiere ajustes para avanzar en las metas.
 */
@Service
public class AsistenteAhorroService {

    /** A partir de este porcentaje de uso el presupuesto pasa a ATENCION. */
    static final int UMBRAL_ATENCION = 80;

    /** Porcentaje de recorte que FinanBot propone sobre la categoría de mayor gasto. */
    private static final BigDecimal RECORTE_SUGERIDO = new BigDecimal("0.10");

    private final AgregadorClient agregador;
    private final MetaService metaService;

    public AsistenteAhorroService(AgregadorClient agregador, MetaService metaService) {
        this.agregador = agregador;
        this.metaService = metaService;
    }

    public AsistenteAhorroResponse evaluar(Long titularId, String mesTexto) {
        YearMonth mes = Periodos.parsearMes(mesTexto, YearMonth.now());
        boolean enCurso = Periodos.esMesEnCurso(mes);

        List<MovimientoDto> movimientos = agregador.movimientos(titularId, mes.toString());
        List<PresupuestoDto> presupuestosAgregador = agregador.presupuestos(titularId, mes.toString());
        List<MetaResponse> metas = metaService.listar(titularId);

        LocalDate hasta = Periodos.hastaConDatos(movimientos, mes);
        int transcurridos = hasta.getDayOfMonth();
        int restantes = enCurso ? mes.lengthOfMonth() - transcurridos : 0;

        BigDecimal ingresos = movimientos.stream().filter(MovimientoDto::esIngreso)
                .map(MovimientoDto::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> gastosPorCategoria = movimientos.stream().filter(MovimientoDto::esGasto)
                .collect(Collectors.groupingBy(MovimientoDto::categoria,
                        Collectors.reducing(BigDecimal.ZERO, m -> m.monto().negate(), BigDecimal::add)));
        BigDecimal gastos = gastosPorCategoria.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // Estimación lineal: si el mes sigue al mismo ritmo, ¿cuánto se gastará en total?
        BigDecimal proyectado = enCurso
                ? gastos.multiply(BigDecimal.valueOf(mes.lengthOfMonth()))
                        .divide(BigDecimal.valueOf(transcurridos), 0, RoundingMode.HALF_UP)
                : gastos;
        BigDecimal ahorroEstimado = ingresos.subtract(proyectado);

        List<EstadoPresupuesto> presupuestos = presupuestosAgregador.stream()
                .map(p -> estado(p, restantes))
                .sorted(Comparator.comparingInt(EstadoPresupuesto::porcentaje).reversed())
                .toList();
        BigDecimal presupuestoTotal = presupuestos.stream().map(EstadoPresupuesto::montoLimite)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal presupuestoRestante = presupuestos.stream().map(EstadoPresupuesto::restante)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal paraMetas = metas.stream().filter(m -> !m.cumplida() && m.ahorroMensualSugerido() != null)
                .map(MetaResponse::ahorroMensualSugerido).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> alertas = alertas(presupuestos, restantes);
        List<String> sugerencias = sugerencias(mes, enCurso, ingresos, ahorroEstimado, paraMetas,
                gastosPorCategoria, presupuestos, metas);

        return new AsistenteAhorroResponse(titularId, mes.toString(), mes.atDay(1), hasta, transcurridos, restantes,
                ingresos, gastos, ingresos.subtract(gastos), proyectado, ahorroEstimado, presupuestoTotal,
                presupuestoRestante, presupuestos, metas, paraMetas, alertas, sugerencias);
    }

    private static EstadoPresupuesto estado(PresupuestoDto p, int diasRestantes) {
        BigDecimal restante = p.montoLimite().subtract(p.gastado()).max(BigDecimal.ZERO);
        String estado = p.excedido() ? "EXCEDIDO" : p.porcentaje() >= UMBRAL_ATENCION ? "ATENCION" : "AL_DIA";
        BigDecimal porDia = diasRestantes > 0
                ? restante.divide(BigDecimal.valueOf(diasRestantes), 0, RoundingMode.DOWN)
                : null;
        return new EstadoPresupuesto(p.categoria(), p.montoLimite(), p.gastado(), restante, p.porcentaje(),
                estado, porDia);
    }

    private static List<String> alertas(List<EstadoPresupuesto> presupuestos, int diasRestantes) {
        List<String> alertas = new ArrayList<>();
        for (EstadoPresupuesto p : presupuestos) {
            if ("EXCEDIDO".equals(p.estado())) {
                alertas.add("Superaste el presupuesto de " + p.categoria() + ": llevas " + Formato.pesos(p.gastado())
                        + " de " + Formato.pesos(p.montoLimite()) + " (" + p.porcentaje() + " %).");
            } else if ("ATENCION".equals(p.estado())) {
                alertas.add("Atención: ya usaste el " + p.porcentaje() + " % del presupuesto de " + p.categoria()
                        + ". Te quedan " + Formato.pesos(p.restante())
                        + (diasRestantes > 0 ? " para " + diasRestantes + " días (unos "
                        + Formato.pesos(p.disponiblePorDia()) + " por día)." : "."));
            }
        }
        return alertas;
    }

    private static List<String> sugerencias(YearMonth mes, boolean enCurso, BigDecimal ingresos, BigDecimal ahorroEstimado,
                                            BigDecimal paraMetas, Map<String, BigDecimal> gastosPorCategoria,
                                            List<EstadoPresupuesto> presupuestos, List<MetaResponse> metas) {
        List<String> s = new ArrayList<>();

        if (ingresos.signum() == 0) {
            s.add("No hay ingresos registrados en " + Formato.mes(mes) + ", así que no se puede estimar el ahorro.");
        } else if (enCurso && ahorroEstimado.signum() > 0) {
            s.add("Si mantienes este ritmo de gasto, al final del mes te sobrarían unos " + Formato.pesos(ahorroEstimado)
                    + " (" + Formato.porcentaje(ahorroEstimado, ingresos) + " % de tus ingresos)."
                    + " Es una estimación, no un saldo garantizado.");
        } else if (enCurso) {
            s.add("Si mantienes este ritmo de gasto, al final del mes gastarías " + Formato.pesos(ahorroEstimado.negate())
                    + " más de lo que recibiste. Revisa tus categorías de mayor gasto.");
        } else if (ahorroEstimado.signum() > 0) {
            s.add("En " + Formato.mes(mes) + " te sobraron " + Formato.pesos(ahorroEstimado)
                    + " (" + Formato.porcentaje(ahorroEstimado, ingresos) + " % de tus ingresos).");
        } else {
            s.add("En " + Formato.mes(mes) + " gastaste " + Formato.pesos(ahorroEstimado.negate())
                    + " más de lo que recibiste.");
        }

        if (paraMetas.signum() > 0) {
            if (ahorroEstimado.compareTo(paraMetas) >= 0) {
                s.add("Tus metas necesitan " + Formato.pesos(paraMetas)
                        + " al mes y tu ahorro estimado alcanza para cubrirlas. ¡Vas bien!");
            } else {
                s.add("Tus metas necesitan " + Formato.pesos(paraMetas) + " al mes, pero tu ahorro estimado es "
                        + Formato.pesos(ahorroEstimado.max(BigDecimal.ZERO)) + ". Te faltarían "
                        + Formato.pesos(paraMetas.subtract(ahorroEstimado.max(BigDecimal.ZERO))) + ".");
            }
        } else if (metas.isEmpty()) {
            s.add("Aún no tienes metas de ahorro. Definir una te ayuda a saber cuánto apartar cada mes.");
        }

        // Recorte sugerido sobre la categoría con más gasto (sin contar transferencias entre cuentas)
        gastosPorCategoria.entrySet().stream()
                .filter(e -> !"Transferencias".equals(e.getKey()))
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> s.add("Si reduces un 10 % lo que gastas en " + e.getKey() + ", liberarías unos "
                        + Formato.pesos(e.getValue().multiply(RECORTE_SUGERIDO)) + " al mes."));

        // Categorías con gasto importante pero sin presupuesto definido
        Set<String> conPresupuesto = presupuestos.stream().map(EstadoPresupuesto::categoria)
                .collect(Collectors.toSet());
        gastosPorCategoria.entrySet().stream()
                .filter(e -> !conPresupuesto.contains(e.getKey()) && !"Transferencias".equals(e.getKey()))
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> s.add(e.getKey() + " no tiene presupuesto y ya llevas " + Formato.pesos(e.getValue())
                        + ". Definirle un límite te ayudaría a controlarlo."));
        return s;
    }
}
