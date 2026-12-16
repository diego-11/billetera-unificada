package com.billetera.analisis.service;

import com.billetera.analisis.cliente.AgregadorClient;
import com.billetera.analisis.cliente.CuentaDto;
import com.billetera.analisis.dto.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * FinanBot: interpreta la pregunta del titular, decide qué herramienta usar
 * (analista de gastos, asistente de ahorro, metas o saldos) y redacta la respuesta con los datos reales.
 *
 * La intención se detecta por palabras clave, sin un modelo de lenguaje: así las respuestas son predecibles,
 * siempre están respaldadas por los datos y no dependen de servicios externos ni de API keys.
 */
@Service
public class FinanBotService {

    static final List<String> PREGUNTAS_SUGERIDAS = List.of(
            "¿En qué estoy gastando más este mes?",
            "¿Cómo voy comparado con el mes pasado?",
            "¿Cuánto llevo en comida?",
            "¿Cómo van mis presupuestos?",
            "¿Cuánto puedo ahorrar este mes?",
            "¿Cómo van mis metas de ahorro?",
            "¿Cuál es mi saldo total?");

    /** Palabras que el usuario puede usar para referirse a cada categoría del Categorizador de agregador-service. */
    private static final Map<String, List<String>> SINONIMOS = new LinkedHashMap<>();

    static {
        SINONIMOS.put("Alimentación", List.of("alimentacion", "comida", "mercado", "restaurante", "supermercado", "domicilio"));
        SINONIMOS.put("Transporte", List.of("transporte", "taxi", "gasolina", "bus", "peaje", "parqueadero"));
        SINONIMOS.put("Servicios", List.of("servicios", "luz", "energia", "internet", "agua", "celular"));
        SINONIMOS.put("Entretenimiento", List.of("entretenimiento", "cine", "streaming", "diversion", "concierto"));
        SINONIMOS.put("Salud", List.of("salud", "drogueria", "farmacia", "medico", "clinica"));
        SINONIMOS.put("Compras", List.of("compras", "ropa", "almacen", "compra en linea"));
        SINONIMOS.put("Transferencias", List.of("transferencia"));
    }

    private final AnalistaGastosService analista;
    private final AsistenteAhorroService asistente;
    private final MetaService metas;
    private final AgregadorClient agregador;

    public FinanBotService(AnalistaGastosService analista, AsistenteAhorroService asistente,
                           MetaService metas, AgregadorClient agregador) {
        this.analista = analista;
        this.asistente = asistente;
        this.metas = metas;
        this.agregador = agregador;
    }

    public ChatResponse responder(ChatRequest req) {
        String texto = normalizar(req.pregunta());
        YearMonth mes = mesMencionado(texto);
        String categoria = categoriaMencionada(texto);
        Long t = req.titularId();

        if (contiene(texto, "meta")) {
            return conPregunta(req, metas(t));
        }
        if (categoria != null) {
            return conPregunta(req, categoria(t, categoria, mes));
        }
        if (contiene(texto, "presupuesto", "limite", "me pase", "alerta")) {
            return conPregunta(req, presupuestos(t, mes));
        }
        if (contiene(texto, "ahorr", "sobra", "cuanto puedo")) {
            return conPregunta(req, ahorro(t, mes));
        }
        if (contiene(texto, "compar", "mes pasado", "mes anterior", "aument", "subio", "bajo", "diferencia")) {
            return conPregunta(req, comparar(t, mes));
        }
        if (contiene(texto, "gasto mas", "gastando mas", "mayor gasto", "en que gasto", "donde se va", "en que se me va")) {
            return conPregunta(req, gastoMayor(t, mes));
        }
        if (contiene(texto, "saldo", "cuanto tengo", "dinero tengo", "plata tengo")) {
            return conPregunta(req, saldo(t));
        }
        if (contiene(texto, "resumen", "como voy", "como estoy", "como van mis finanzas")) {
            return conPregunta(req, resumen(t, mes));
        }
        if (contiene(texto, "hola", "buenas", "ayuda", "que puedes", "quien eres")) {
            return conPregunta(req, new ChatResponse(null, "SALUDO",
                    "¡Hola! Soy FinanBot. Analizo los movimientos de tus cuentas vinculadas para explicarte en qué "
                            + "gastas, cómo cambió frente a otros meses, cómo van tus presupuestos y cuánto podrías ahorrar. "
                            + "No hago transferencias ni muevo tu dinero.",
                    List.of(), null, PREGUNTAS_SUGERIDAS));
        }
        return conPregunta(req, new ChatResponse(null, "DESCONOCIDA",
                "No entendí bien tu pregunta. Puedo ayudarte con tus gastos, presupuestos, ahorro, metas y saldo. "
                        + "Prueba con alguna de estas:",
                List.of(), null, PREGUNTAS_SUGERIDAS));
    }

    // ---------------------------------------------------------------- herramientas

    private ChatResponse gastoMayor(Long t, YearMonth mes) {
        AnalisisGastosResponse a = analista.analizar(t, texto(mes), null);
        if (a.mayorCategoria() == null) {
            return sinGastos(a);
        }
        CategoriaComparada top = a.categorias().get(0);
        String respuesta = "Según los movimientos registrados en tus cuentas, tu categoría con mayor gasto es "
                + top.categoria() + ". Llevas " + Formato.pesos(top.gastado()) + ", el " + top.porcentajeDelTotal()
                + " % de tus gastos del periodo. Si quieres, pregúntame cómo vas comparado con el mes pasado.";
        List<String> detalles = a.categorias().stream().filter(c -> c.gastado().signum() > 0).limit(5)
                .map(c -> c.categoria() + ": " + Formato.pesos(c.gastado()) + " (" + c.porcentajeDelTotal() + " %)")
                .toList();
        return new ChatResponse(null, "GASTO_MAYOR", respuesta, detalles, periodo(a), List.of(
                "¿Cómo voy comparado con el mes pasado?", "¿Cuánto llevo en " + top.categoria().toLowerCase() + "?"));
    }

    private ChatResponse comparar(Long t, YearMonth mes) {
        AnalisisGastosResponse a = analista.analizar(t, texto(mes), null);
        if (a.totalGastos().signum() == 0) {
            return sinGastos(a);
        }
        // hallazgos[0] es el periodo y hallazgos[1] la mayor categoría: la comparación empieza en el índice 2
        String respuesta = a.hallazgos().get(2);
        List<String> detalles = a.hallazgos().subList(3, a.hallazgos().size());
        return new ChatResponse(null, "COMPARAR", respuesta, detalles, periodo(a), List.of(
                "¿En qué estoy gastando más este mes?", "¿Cuánto puedo ahorrar este mes?"));
    }

    private ChatResponse categoria(Long t, String categoria, YearMonth mes) {
        AnalisisGastosResponse a = analista.analizar(t, texto(mes), null);
        CategoriaComparada c = a.categorias().stream().filter(x -> x.categoria().equals(categoria)).findFirst()
                .orElse(null);
        if (c == null || c.gastado().signum() == 0) {
            return new ChatResponse(null, "GASTO_CATEGORIA", "No tienes gastos de " + categoria + " en este periodo.",
                    List.of(), periodo(a), PREGUNTAS_SUGERIDAS.subList(0, 2));
        }
        boolean enCurso = Periodos.esMesEnCurso(YearMonth.parse(a.mes()));
        String otroMes = Formato.mes(YearMonth.parse(a.mesComparado()));
        StringBuilder r = new StringBuilder("En " + categoria + (enCurso ? " llevas " : " gastaste ")
                + Formato.pesos(c.gastado()) + " (" + c.porcentajeDelTotal() + " % de tus gastos).");
        if (c.variacionPorcentaje() != null) {
            int variacion = Math.abs(c.variacionPorcentaje());
            r.append(variacion < 5
                    ? " Es casi lo mismo que en " + (enCurso ? "el mismo periodo de " : "") + otroMes
                    : " Es un " + variacion + " % " + (c.variacionPorcentaje() > 0 ? "más" : "menos") + " que en "
                    + (enCurso ? "el mismo periodo de " : "") + otroMes)
                    .append(" (").append(Formato.pesos(c.gastadoAnterior())).append(").");
        }
        List<String> detalles = new ArrayList<>();
        // Si el otro mes tiene datos incompletos, el analista lo advierte: se conserva la advertencia
        a.hallazgos().stream().filter(h -> h.startsWith("Ojo:")).forEach(detalles::add);
        // Si la categoría tiene presupuesto, se informa cómo va
        asistente.evaluar(t, texto(mes)).presupuestos().stream()
                .filter(p -> p.categoria().equals(categoria)).findFirst()
                .ifPresent(p -> detalles.add("Presupuesto de " + categoria + ": " + Formato.pesos(p.montoLimite())
                        + ", usado " + p.porcentaje() + " % (" + p.estado().replace('_', ' ').toLowerCase() + ")."));
        return new ChatResponse(null, "GASTO_CATEGORIA", r.toString(), detalles, periodo(a),
                List.of("¿Cómo van mis presupuestos?", "¿En qué estoy gastando más este mes?"));
    }

    private ChatResponse presupuestos(Long t, YearMonth mes) {
        AsistenteAhorroResponse a = asistente.evaluar(t, texto(mes));
        if (a.presupuestos().isEmpty()) {
            return new ChatResponse(null, "PRESUPUESTO", "No tienes presupuestos definidos para este mes. "
                    + "Puedes crearlos en la sección Presupuestos.", List.of(), periodo(a), PREGUNTAS_SUGERIDAS.subList(0, 2));
        }
        long excedidos = a.presupuestos().stream().filter(p -> "EXCEDIDO".equals(p.estado())).count();
        String respuesta = excedidos == 0
                ? "Vas bien: ningún presupuesto está superado. Te quedan " + Formato.pesos(a.presupuestoRestante())
                + " de " + Formato.pesos(a.presupuestoTotal()) + " en total."
                : "Tienes " + excedidos + " de " + a.presupuestos().size() + " presupuestos superados.";
        List<String> detalles = new ArrayList<>(a.alertas());
        if (detalles.isEmpty()) {
            a.presupuestos().forEach(p -> detalles.add(p.categoria() + ": " + p.porcentaje() + " % usado, quedan "
                    + Formato.pesos(p.restante()) + "."));
        }
        return new ChatResponse(null, "PRESUPUESTO", respuesta, detalles, periodo(a),
                List.of("¿Cuánto puedo ahorrar este mes?", "¿En qué estoy gastando más este mes?"));
    }

    private ChatResponse ahorro(Long t, YearMonth mes) {
        AsistenteAhorroResponse a = asistente.evaluar(t, texto(mes));
        return new ChatResponse(null, "AHORRO", a.sugerencias().get(0),
                a.sugerencias().subList(1, a.sugerencias().size()), periodo(a),
                List.of("¿Cómo van mis metas de ahorro?", "¿Cómo van mis presupuestos?"));
    }

    private ChatResponse metas(Long t) {
        List<MetaResponse> lista = metas.listar(t);
        if (lista.isEmpty()) {
            return new ChatResponse(null, "METAS", "Aún no tienes metas de ahorro. Crear una te ayuda a saber "
                    + "cuánto apartar cada mes.", List.of(), null, List.of("¿Cuánto puedo ahorrar este mes?"));
        }
        long cumplidas = lista.stream().filter(MetaResponse::cumplida).count();
        String respuesta = "Tienes " + lista.size() + " metas de ahorro" + (cumplidas > 0 ? " y ya cumpliste "
                + cumplidas + "." : ".");
        List<String> detalles = lista.stream().map(m -> m.nombre() + ": " + m.porcentaje() + " % ("
                + Formato.pesos(m.montoAhorrado()) + " de " + Formato.pesos(m.montoObjetivo()) + ")"
                + (m.cumplida() ? " ✔ cumplida" : m.ahorroMensualSugerido() != null
                ? ", ahorra " + Formato.pesos(m.ahorroMensualSugerido()) + " al mes para llegar a tiempo" : ""))
                .toList();
        return new ChatResponse(null, "METAS", respuesta, detalles, null,
                List.of("¿Cuánto puedo ahorrar este mes?"));
    }

    private ChatResponse saldo(Long t) {
        List<CuentaDto> cuentas = agregador.cuentas(t);
        BigDecimal total = cuentas.stream().map(CuentaDto::saldo).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<String> detalles = cuentas.stream()
                .map(c -> c.bancoNombre() + " · " + (c.alias() != null ? c.alias() : c.numeroEnmascarado()) + ": "
                        + Formato.pesos(c.saldo())).toList();
        return new ChatResponse(null, "SALDO", "Tu saldo consolidado en " + cuentas.size() + " cuentas es de "
                + Formato.pesos(total) + ", según la última sincronización con tus bancos.", detalles, null,
                List.of("¿En qué estoy gastando más este mes?"));
    }

    private ChatResponse resumen(Long t, YearMonth mes) {
        AsistenteAhorroResponse a = asistente.evaluar(t, texto(mes));
        AnalisisGastosResponse g = analista.analizar(t, texto(mes), null);
        String respuesta = "Llevas " + Formato.pesos(a.ingresos()) + " de ingresos y " + Formato.pesos(a.gastos())
                + " de gastos." + (g.mayorCategoria() != null ? " Tu mayor gasto es " + g.mayorCategoria() + "." : "");
        List<String> detalles = new ArrayList<>();
        if (!a.alertas().isEmpty()) {
            detalles.add("Tienes " + a.alertas().size() + " alerta(s) de presupuesto.");
        }
        detalles.add(a.sugerencias().get(0));
        return new ChatResponse(null, "RESUMEN", respuesta, detalles, periodo(a),
                List.of("¿Cómo van mis presupuestos?", "¿Cómo voy comparado con el mes pasado?"));
    }

    private static ChatResponse sinGastos(AnalisisGastosResponse a) {
        return new ChatResponse(null, "SIN_DATOS", "No encontré gastos en este periodo. Sincroniza tus cuentas "
                + "para traer los movimientos más recientes.", List.of(), periodo(a), PREGUNTAS_SUGERIDAS.subList(0, 2));
    }

    // ---------------------------------------------------------------- interpretación del texto

    /** Minúsculas, sin tildes ni signos, para comparar palabras clave sin importar cómo escriba el usuario. */
    static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).replaceAll("[¿?¡!.,;:]", " ").replaceAll("\\s+", " ").trim();
    }

    /**
     * true si alguna clave aparece al INICIO de una palabra del texto: "ahorr" encuentra "ahorrar" y "ahorro",
     * pero "bajo" no se confunde con "trabajo".
     */
    private static boolean contiene(String texto, String... claves) {
        String conEspacio = " " + texto;
        return Arrays.stream(claves).anyMatch(c -> conEspacio.contains(" " + c));
    }

    /** true si la palabra aparece completa: "mayo" no se confunde con "mayor". */
    private static boolean palabra(String texto, String palabra) {
        return (" " + texto + " ").contains(" " + palabra + " ");
    }

    private static String categoriaMencionada(String texto) {
        return SINONIMOS.entrySet().stream()
                .filter(e -> e.getValue().stream().anyMatch(s -> contiene(texto, s)))
                .map(Map.Entry::getKey).findFirst().orElse(null);
    }

    /** "¿cuánto gasté en noviembre?" → 2026-11. Si el mes nombrado aún no llega este año, es del año pasado. */
    private static YearMonth mesMencionado(String texto) {
        YearMonth actual = YearMonth.now();
        if (contiene(texto, "mes pasado", "mes anterior") && !contiene(texto, "compar", "con el mes")) {
            return actual.minusMonths(1);
        }
        for (Month m : Month.values()) {
            String nombre = normalizar(m.getDisplayName(java.time.format.TextStyle.FULL, Locale.of("es")));
            if (palabra(texto, nombre)) {
                YearMonth ym = YearMonth.of(actual.getYear(), m);
                return ym.isAfter(actual) ? ym.minusYears(1) : ym;
            }
        }
        return null;
    }

    private static String texto(YearMonth mes) {
        return mes == null ? null : mes.toString();
    }

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static String periodo(AnalisisGastosResponse a) {
        return "del " + a.desde().format(FECHA) + " al " + a.hasta().format(FECHA);
    }

    private static String periodo(AsistenteAhorroResponse a) {
        return "del " + a.desde().format(FECHA) + " al " + a.hasta().format(FECHA);
    }

    private static ChatResponse conPregunta(ChatRequest req, ChatResponse r) {
        return new ChatResponse(req.pregunta(), r.intencion(), r.respuesta(), r.detalles(), r.periodo(),
                r.preguntasSugeridas());
    }
}
