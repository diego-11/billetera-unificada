package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.Banco;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Administración de bancos disponibles (CRUD completo). */
@Controller
@RequestMapping("/bancos")
public class BancoWebController {

    private static final ParameterizedTypeReference<List<Banco>> BANCOS = new ParameterizedTypeReference<>() {
    };

    private final ApiClient api;

    public BancoWebController(ApiClient api) {
        this.api = api;
    }

    @ModelAttribute("activo")
    public String activo() {
        return "bancos";
    }

    @GetMapping
    public String listar(Model model) {
        try {
            model.addAttribute("bancos", api.get("/api/bancos", BANCOS));
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("bancos", List.of());
        }
        return "bancos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new Banco());
        return "bancos/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("form", api.get("/api/bancos/{id}", Banco.class, id));
            return "bancos/form";
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/bancos";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") Banco form, Model model, RedirectAttributes flash) {
        Map<String, Object> req = new HashMap<>();
        req.put("codigo", form.getCodigo());
        req.put("nombre", form.getNombre());
        req.put("urlApi", form.getUrlApi());
        req.put("formato", form.getFormato());
        req.put("activo", form.isActivo());
        try {
            if (form.getId() == null) {
                api.post("/api/bancos", req, Banco.class);
                flash.addFlashAttribute("mensaje", "Banco " + form.getNombre() + " registrado");
            } else {
                api.put("/api/bancos/{id}", req, Banco.class, form.getId());
                flash.addFlashAttribute("mensaje", "Banco " + form.getNombre() + " actualizado");
            }
            return "redirect:/bancos";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            return "bancos/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            api.delete("/api/bancos/{id}", id);
            flash.addFlashAttribute("mensaje", "Banco eliminado");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bancos";
    }
}
