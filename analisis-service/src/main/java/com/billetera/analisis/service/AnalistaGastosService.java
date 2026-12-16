package com.billetera.analisis.service;

import com.billetera.analisis.cliente.AgregadorClient;
import com.billetera.analisis.cliente.MovimientoDto;
import com.billetera.analisis.dto.AnalisisGastosResponse;
import com.billetera.analisis.dto.CategoriaComparada;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Funcionalidad 1 de la propuesta: ANALISTA INTELIGENTE DE GASTOS.
 * Agrupa los egresos por categoría, compara con otro periodo y redacta hallazgos en lenguaje sencillo.
 */
@Service
public class AnalistaGastosService {

    /** Por debajo de este porcentaje de cambio una categoría se considera estable. */
    private static final int UMBRAL_CAMBIO = 5;

    /** Días sin movimientos al inicio de un mes que se aceptan antes de advertir que faltan datos. */
    private static final int DIAS_TOLERANCIA = 3;

    private final AgregadorClient agregador;

    public AnalistaGastosService(AgregadorClient agregador) {
        this.agregador = agregador;
    }

    /**
     * @param mesTexto     mes a analizar (yyyy-MM); null = mes actual
     * @param compararTexto mes de comparación (yyyy-MM); null = mes anterior al analizado
     */
    public AnalisisGastosResponse analizar(Long titularId, String mesTexto, String compararTexto) {
        YearMonth mes = parsear(mesTexto, YearMonth.now());
        YearMonth comparado = parsear(compararTexto, mes.minusMonths(1));
        if (mes.isAfter(YearMonth.now()) || comparado.isAfter(YearMonth.now())) {
            throw ApiException.invalido("No hay datos de meses futuros");
        }
        if (mes.equals(comparado)) {
            throw ApiException.invalido("Elige dos meses distintos para comparar");
        }

        List<MovimientoDto> actuales = agregador.movimientos(titularId, mes.toString());
        List<MovimientoDto> anteriores = agregador.movimientos(titularId, comparado.toString());

        // Comparación justa: si el mes analizado aún no termina, se compara contra los mismos días del otro mes
        LocalDate hasta = mes.equals(YearMonth.now()) ? ultimoDiaConDatos(actuales, mes) : mes.atEndOfMonth();
        int diaCorte = hasta.getDayOfMonth();
        LocalDate hastaComparado = comparado.atDay(Math.min(diaCorte, comparado.lengthOfMonth()));
        if (diaCorte == mes.lengthOfMonth()) {
            hastaComparado = comparado.atEndOfMonth();
        }
        final LocalDate limiteAnterior = hastaComparado;
        anteriores = anteriores.stream().filter(m -> !m.fecha().isAfter(limiteAnterior)).toList();
        // Si el otro mes no tiene datos desde su inicio (historial corto), la comparación no es exacta
        LocalDate primerDatoAnterior = anteriores.stream().map(MovimientoDto::fecha)
                .min(Comparator.naturalOrder()).orElse(null);

        Map<String, BigDecimal> gastos = gastosPorCategoria(actuales);
        Map<String, BigDecimal> gastosAntes = gastosPorCategoria(anteriores);
        BigDecimal total = suma(gastos.values());
        BigDecimal totalAntes = suma(gastosAntes.values());
        BigDecimal ingresos = actuales.stream().filter(MovimientoDto::esIngreso)
                .map(MovimientoDto::monto).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal promedioDiario = total.divide(BigDecimal.valueOf(diaCorte), 0, RoundingMode.HALF_UP);

        Set<String> todas = new TreeSet<>(gastos.keySet());
        todas.addAll(gastosAntes.keySet());
        List<CategoriaComparada> categorias = todas.stream()
                .map(c -> comparar(c, gastos.getOrDefault(c, BigDecimal.ZERO),
                        gastosAntes.getOrDefault(c, BigDecimal.ZERO), total))
                .sorted(Comparator.comparing(CategoriaComparada::gastado).reversed())
                .toList();
        String mayor = categorias.isEmpty() || categorias.get(0).gastado().signum() == 0
                ? null : categorias.get(0).categoria();

        AnalisisGastosResponse analisis = new AnalisisGastosResponse(titularId, mes.toString(), mes.atDay(1), hasta,
                comparado.toString(), comparado.atDay(1), hastaComparado, total, totalAntes, total.subtract(totalAntes),
                Formato.variacion(total, totalAntes), ingresos, promedioDiario, mayor, categorias, new ArrayList<>());
        escribirHallazgos(analisis, mes, comparado);
        if (primerDatoAnterior != null && primerDatoAnterior.isAfter(comparado.atDay(1).plusDays(DIAS_TOLERANCIA))) {
            analisis.hallazgos().add("Ojo: de " + Formato.mes(comparado) + " solo hay movimientos desde el "
                    + primerDatoAnterior.getDayOfMonth() + ", así que la comparación puede exagerar la diferencia.");
        }
        return analisis;
    }

    /** Agrega a la respuesta explicaciones en lenguaje sencillo, siempre indicando el periodo. */
    private void escribirHallazgos(AnalisisGastosResponse a, YearMonth mes, YearMonth comparado) {
        List<String> h = a.hallazgos();
        h.add("Periodo analizado: del " + a.desde().getDayOfMonth() + " al " + a.hasta().getDayOfMonth() + " de "
                + Formato.mes(mes) + ", comparado con el " + a.desdeComparado().getDayOfMonth() + " al "
                + a.hastaComparado().getDayOfMonth() + " de " + Formato.mes(comparado) + ".");
        if (a.totalGastos().signum() == 0) {
            h.add("No hay gastos registrados en este periodo. Sincroniza tus cuentas para traer los movimientos.");
            return;
        }
        CategoriaComparada top = a.categorias().get(0);
        h.add("Tu categoría con mayor gasto es " + top.categoria() + ": " + Formato.pesos(top.gastado())
                + " (" + top.porcentajeDelTotal() + " % de tus gastos).");

        if (a.variacionPorcentaje() == null) {
            h.add("En total gastaste " + Formato.pesos(a.totalGastos())
                    + ". No hay gastos en " + Formato.mes(comparado) + " para comparar.");
        } else if (Math.abs(a.variacionPorcentaje()) < UMBRAL_CAMBIO) {
            h.add("En total gastaste " + Formato.pesos(a.totalGastos()) + ", casi lo mismo que en "
                    + Formato.mes(comparado) + " (" + Formato.pesos(a.totalGastosAnterior()) + ").");
        } else {
            h.add("En total gastaste " + Formato.pesos(a.totalGastos()) + ", un " + Math.abs(a.variacionPorcentaje())
                    + " % " + (a.variacionPorcentaje() > 0 ? "más" : "menos") + " que en el mismo periodo de "
                    + Formato.mes(comparado) + " (" + Formato.pesos(a.totalGastosAnterior()) + ").");
        }

        a.categorias().stream()
                .filter(c -> c.diferencia().signum() > 0 && !"ESTABLE".equals(c.tendencia()))
                .max(Comparator.comparing(CategoriaComparada::diferencia))
                .ifPresent(c -> h.add("Lo que más aumentó fue " + c.categoria() + ": +" + Formato.pesos(c.diferencia())
                        + (c.variacionPorcentaje() == null ? " (antes no tenías gastos ahí)."
                        : " (+" + c.variacionPorcentaje() + " %).")));
        a.categorias().stream()
                .filter(c -> c.diferencia().signum() < 0 && !"ESTABLE".equals(c.tendencia()))
                .min(Comparator.comparing(CategoriaComparada::diferencia))
                .ifPresent(c -> h.add("Lo que más bajó fue " + c.categoria() + ": -" + Formato.pesos(c.diferencia().abs())
                        + " (" + c.variacionPorcentaje() + " %)."));

        h.add("Tu gasto promedio es de " + Formato.pesos(a.gastoPromedioDiario()) + " por día.");
    }

    private static CategoriaComparada comparar(String categoria, BigDecimal actual, BigDecimal antes, BigDecimal total) {
        Integer variacion = Formato.variacion(actual, antes);
        String tendencia;
        if (antes.signum() == 0) {
            tendencia = "NUEVA";
        } else if (actual.signum() == 0) {
            tendencia = "SIN_GASTO";
        } else if (variacion >= UMBRAL_CAMBIO) {
            tendencia = "SUBIO";
        } else if (variacion <= -UMBRAL_CAMBIO) {
            tendencia = "BAJO";
        } else {
            tendencia = "ESTABLE";
        }
        return new CategoriaComparada(categoria, actual, antes, actual.subtract(antes), variacion,
                Formato.porcentaje(actual, total), tendencia);
    }

    /** Suma de egresos (en positivo) agrupados por categoría. */
    private static Map<String, BigDecimal> gastosPorCategoria(List<MovimientoDto> movimientos) {
        return movimientos.stream().filter(MovimientoDto::esGasto)
                .collect(Collectors.groupingBy(MovimientoDto::categoria,
                        Collectors.reducing(BigDecimal.ZERO, m -> m.monto().negate(), BigDecimal::add)));
    }

    private static BigDecimal suma(Collection<BigDecimal> valores) {
        return valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Último día del mes en curso que tiene movimientos (o hoy si aún no hay ninguno). */
    private static LocalDate ultimoDiaConDatos(List<MovimientoDto> movimientos, YearMonth mes) {
        LocalDate hoy = LocalDate.now();
        return movimientos.stream().map(MovimientoDto::fecha).filter(f -> YearMonth.from(f).equals(mes))
                .max(Comparator.naturalOrder())
                .map(f -> f.isAfter(hoy) ? f : hoy)
                .orElse(hoy);
    }

    private static YearMonth parsear(String texto, YearMonth porDefecto) {
        if (texto == null || texto.isBlank()) {
            return porDefecto;
        }
        try {
            return YearMonth.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw ApiException.invalido("El mes debe tener formato yyyy-MM");
        }
    }
}
