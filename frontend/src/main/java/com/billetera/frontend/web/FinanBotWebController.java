package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.finanbot.AnalisisGastos;
import com.billetera.frontend.dto.finanbot.AsistenteAhorro;
import com.billetera.frontend.dto.finanbot.ChatRespuesta;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Página de FinanBot: análisis de gastos, asistente de ahorro y chat.
 * Todo se consulta a analisis-service a través del API Gateway.
 */
@Controller
@RequestMapping("/finanbot")
public class FinanBotWebController {

    /** Conversación guardada en la sesión HTTP (se pierde al cerrar sesión). */
    private static final String CHAT = "finanbotChat";
    private static final int MAX_MENSAJES = 10;

    private static final List<String> PREGUNTAS_INICIALES = List.of(
            "¿En qué estoy gastando más este mes?",
            "¿Cómo voy comparado con el mes pasado?",
            "¿Cuánto puedo ahorrar este mes?",
            "¿Cómo van mis presupuestos?");

    private final ApiClient api;

    public FinanBotWebController(ApiClient api) {
        this.api = api;
    }

    @ModelAttribute("activo")
    public String activo() {
        return "finanbot";
    }

    @GetMapping
    public String ver(@RequestParam(required = false) String mes, HttpSession session, Model model) {
        Long titularId = Sesion.titularId(session);
        String filtroMes = mes == null ? "" : mes;
        model.addAttribute("mes", filtroMes);

        List<String> errores = new ArrayList<>();
        try {
            model.addAttribute("g", api.get("/api/analisis/gastos?titularId={t}&mes={m}", AnalisisGastos.class,
                    titularId, filtroMes));
        } catch (ApiException e) {
            errores.add(e.getMessage());
            model.addAttribute("g", AnalisisGastos.vacio());
        }
        try {
            model.addAttribute("a", api.get("/api/analisis/ahorro?titularId={t}&mes={m}", AsistenteAhorro.class,
                    titularId, filtroMes));
        } catch (ApiException e) {
            errores.add(e.getMessage());
            model.addAttribute("a", AsistenteAhorro.vacio());
        }
        if (!errores.isEmpty()) {
            model.addAttribute("error", errores.get(0));
        }

        List<ChatRespuesta> chat = conversacion(session);
        model.addAttribute("chat", chat);
        model.addAttribute("sugeridas", chat.isEmpty() || chat.get(chat.size() - 1).preguntasSugeridas() == null
                ? PREGUNTAS_INICIALES : chat.get(chat.size() - 1).preguntasSugeridas());
        return "finanbot/index";
    }

    /** Envía la pregunta a FinanBot y la agrega a la conversación. */
    @PostMapping("/preguntar")
    public String preguntar(@RequestParam String pregunta, @RequestParam(required = false) String mes,
                            HttpSession session, RedirectAttributes flash) {
        try {
            ChatRespuesta r = api.post("/api/analisis/chat",
                    Map.of("titularId", Sesion.titularId(session), "pregunta", pregunta), ChatRespuesta.class);
            List<ChatRespuesta> chat = conversacion(session);
            chat.add(r);
            if (chat.size() > MAX_MENSAJES) {
                chat.remove(0);
            }
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/finanbot" + (mes == null || mes.isBlank() ? "" : "?mes=" + mes) + "#chat";
    }

    @PostMapping("/limpiar")
    public String limpiar(HttpSession session) {
        session.removeAttribute(CHAT);
        return "redirect:/finanbot#chat";
    }

    @SuppressWarnings("unchecked")
    private static List<ChatRespuesta> conversacion(HttpSession session) {
        List<ChatRespuesta> chat = (List<ChatRespuesta>) session.getAttribute(CHAT);
        if (chat == null) {
            chat = new ArrayList<>();
            session.setAttribute(CHAT, chat);
        }
        return chat;
    }
}
