package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.Presupuesto;
import com.billetera.frontend.dto.PresupuestoForm;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Presupuestos mensuales por categoría (CRUD completo). */
@Controller
@RequestMapping("/presupuestos")
public class PresupuestoWebController {

    private static final ParameterizedTypeReference<List<Presupuesto>> PRESUPUESTOS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<String>> TEXTOS = new ParameterizedTypeReference<>() {
    };

    private final ApiClient api;

    public PresupuestoWebController(ApiClient api) {
        this.api = api;
    }

    @ModelAttribute("activo")
    public String activo() {
        return "presupuestos";
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String mes, HttpSession session, Model model) {
        if (mes == null || mes.isBlank()) {
            mes = YearMonth.now().toString();
        }
        model.addAttribute("mes", mes);
        try {
            model.addAttribute("presupuestos", api.get("/api/presupuestos?titularId={t}&mes={m}", PRESUPUESTOS,
                    Sesion.titularId(session), mes));
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("presupuestos", List.of());
        }
        return "presupuestos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        PresupuestoForm form = new PresupuestoForm();
        form.setMes(YearMonth.now().toString());
        return mostrarForm(form, model);
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes flash) {
        try {
            Presupuesto p = api.get("/api/presupuestos/{id}", Presupuesto.class, id);
            if (!p.getTitularId().equals(Sesion.titularId(session))) {
                throw new ApiException(403, "Ese presupuesto no te pertenece");
            }
            PresupuestoForm form = new PresupuestoForm();
            form.setId(p.getId());
            form.setCategoria(p.getCategoria());
            form.setMes(p.getMes());
            form.setMontoLimite(p.getMontoLimite());
            return mostrarForm(form, model);
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/presupuestos";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") PresupuestoForm form, HttpSession session, Model model,
                          RedirectAttributes flash) {
        Map<String, Object> req = new HashMap<>();
        req.put("titularId", Sesion.titularId(session));
        req.put("categoria", form.getCategoria());
        req.put("mes", form.getMes());
        req.put("montoLimite", form.getMontoLimite());
        try {
            if (form.getId() == null) {
                api.post("/api/presupuestos", req, Presupuesto.class);
                flash.addFlashAttribute("mensaje", "Presupuesto de " + form.getCategoria() + " creado");
            } else {
                api.put("/api/presupuestos/{id}", req, Presupuesto.class, form.getId());
                flash.addFlashAttribute("mensaje", "Presupuesto de " + form.getCategoria() + " actualizado");
            }
            return "redirect:/presupuestos?mes=" + form.getMes();
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            return mostrarForm(form, model);
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            api.delete("/api/presupuestos/{id}", id);
            flash.addFlashAttribute("mensaje", "Presupuesto eliminado");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/presupuestos";
    }

    private String mostrarForm(PresupuestoForm form, Model model) {
        model.addAttribute("form", form);
        try {
            model.addAttribute("categorias", api.get("/api/categorias", TEXTOS).stream()
                    .filter(c -> !"Ingresos".equals(c)).toList());
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categorias", List.of());
        }
        return "presupuestos/form";
    }
}
