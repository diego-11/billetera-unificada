package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.finanbot.MetaAhorro;
import com.billetera.frontend.dto.finanbot.MetaForm;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Metas de ahorro de FinanBot (CRUD completo + abonos), consumiendo /api/metas a través del gateway. */
@Controller
@RequestMapping("/metas")
public class MetaWebController {

    private static final ParameterizedTypeReference<List<MetaAhorro>> METAS = new ParameterizedTypeReference<>() {
    };

    private final ApiClient api;

    public MetaWebController(ApiClient api) {
        this.api = api;
    }

    /** Las metas son parte de FinanBot: se resalta esa opción del menú. */
    @ModelAttribute("activo")
    public String activo() {
        return "finanbot";
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        try {
            model.addAttribute("metas", api.get("/api/metas?titularId={t}", METAS, Sesion.titularId(session)));
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("metas", List.of());
        }
        return "metas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("form", new MetaForm());
        return "metas/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        try {
            // analisis-service ya verifica que la meta sea del usuario autenticado (si no, 403)
            MetaAhorro m = api.get("/api/metas/{id}", MetaAhorro.class, id);
            MetaForm form = new MetaForm();
            form.setId(m.id());
            form.setNombre(m.nombre());
            form.setMontoObjetivo(m.montoObjetivo());
            form.setMontoAhorrado(m.montoAhorrado());
            form.setFechaLimite(m.fechaLimite());
            model.addAttribute("form", form);
            return "metas/form";
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/metas";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") MetaForm form, HttpSession session, Model model,
                          RedirectAttributes flash) {
        Map<String, Object> req = new HashMap<>();
        req.put("titularId", Sesion.titularId(session));
        req.put("nombre", form.getNombre());
        req.put("montoObjetivo", form.getMontoObjetivo());
        req.put("montoAhorrado", form.getMontoAhorrado());
        req.put("fechaLimite", form.getFechaLimite());
        try {
            if (form.getId() == null) {
                api.post("/api/metas", req, MetaAhorro.class);
                flash.addFlashAttribute("mensaje", "Meta \"" + form.getNombre() + "\" creada");
            } else {
                api.put("/api/metas/{id}", req, MetaAhorro.class, form.getId());
                flash.addFlashAttribute("mensaje", "Meta \"" + form.getNombre() + "\" actualizada");
            }
            return "redirect:/metas";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            return "metas/form";
        }
    }

    /** Suma dinero a lo ahorrado para la meta. */
    @PostMapping("/{id}/abonar")
    public String abonar(@PathVariable Long id, @RequestParam(required = false) BigDecimal monto,
                         RedirectAttributes flash) {
        try {
            if (monto == null) {
                throw new ApiException(400, "Escribe cuánto quieres abonar");
            }
            MetaAhorro m = api.post("/api/metas/{id}/abonos", Map.of("monto", monto), MetaAhorro.class, id);
            flash.addFlashAttribute("mensaje", m.cumplida()
                    ? "🎉 ¡Cumpliste la meta \"" + m.nombre() + "\"!"
                    : "Abono registrado: \"" + m.nombre() + "\" va en " + m.porcentaje() + "%");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/metas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            api.delete("/api/metas/{id}", id);
            flash.addFlashAttribute("mensaje", "Meta eliminada");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/metas";
    }
}
