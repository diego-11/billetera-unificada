package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Administración de usuarios registrados (listar, crear, actualizar y eliminar). */
@Controller
@RequestMapping("/usuarios")
public class UsuarioWebController {

    private static final ParameterizedTypeReference<List<Usuario>> USUARIOS = new ParameterizedTypeReference<>() {
    };

    private final ApiClient api;

    public UsuarioWebController(ApiClient api) {
        this.api = api;
    }

    @ModelAttribute("activo")
    public String activo() {
        return "usuarios";
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        model.addAttribute("usuarioActualId", session.getAttribute(Sesion.USUARIO_ID));
        try {
            model.addAttribute("usuarios", api.get("/api/usuarios", USUARIOS));
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuarios", List.of());
        }
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new Usuario());
        return "usuarios/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("form", api.get("/api/usuarios/{id}", Usuario.class, id));
            model.addAttribute("usuarioActualId", session.getAttribute(Sesion.USUARIO_ID));
            return "usuarios/form";
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/usuarios";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") Usuario form, HttpSession session, Model model,
                          RedirectAttributes flash) {
        Map<String, Object> req = new HashMap<>();
        req.put("nombre", valor(form.getNombre()));
        req.put("email", valor(form.getEmail()));
        req.put("password", valor(form.getPassword()));
        try {
            if (form.getId() == null) {
                api.post("/api/usuarios/registro", req, Usuario.class);
                flash.addFlashAttribute("mensaje", "Usuario " + form.getNombre() + " registrado");
            } else {
                Usuario actualizado = api.put("/api/usuarios/{id}", req, Usuario.class, form.getId());
                if (form.getId().equals(session.getAttribute(Sesion.USUARIO_ID))) {
                    session.setAttribute(Sesion.NOMBRE, actualizado.getNombre());
                }
                flash.addFlashAttribute("mensaje", "Usuario " + actualizado.getNombre() + " actualizado");
            }
            return "redirect:/usuarios";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuarioActualId", session.getAttribute(Sesion.USUARIO_ID));
            return "usuarios/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        if (id.equals(session.getAttribute(Sesion.USUARIO_ID))) {
            flash.addFlashAttribute("error", "No puedes eliminar el usuario con sesión activa");
            return "redirect:/usuarios";
        }
        try {
            api.delete("/api/usuarios/{id}", id);
            flash.addFlashAttribute("mensaje", "Usuario eliminado");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
