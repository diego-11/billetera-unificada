package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.LoginForm;
import com.billetera.frontend.dto.RegistroForm;
import com.billetera.frontend.dto.ResultadoSincronizacion;
import com.billetera.frontend.dto.Titular;
import com.billetera.frontend.dto.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.HashMap;
import java.util.Map;

/** Login, registro y cierre de sesión (usa usuarios-service a través del gateway). */
@Controller
public class AuthController {

    private final ApiClient api;

    public AuthController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {
        if (Sesion.activa(session)) {
            return "redirect:/";
        }
        LoginForm form = new LoginForm();
        form.setEmail("demo@billetera.com");
        model.addAttribute("form", form);
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@ModelAttribute("form") LoginForm form, HttpSession session, Model model) {
        try {
            Usuario usuario = api.post("/api/usuarios/login",
                    Map.of("email", valor(form.getEmail()), "password", valor(form.getPassword())), Usuario.class);
            iniciarSesion(usuario, null, session);
            return "redirect:/";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("form", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@ModelAttribute("form") RegistroForm form, HttpSession session, Model model) {
        try {
            api.post("/api/usuarios/registro", Map.of(
                    "nombre", valor(form.getNombre()),
                    "email", valor(form.getEmail()),
                    "password", valor(form.getPassword())), Usuario.class);
            Usuario usuario = api.post("/api/usuarios/login",
                    Map.of("email", valor(form.getEmail()), "password", valor(form.getPassword())), Usuario.class);
            iniciarSesion(usuario, form.getDocumento(), session);
            return "redirect:/cuentas";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            return "registro";
        }
    }

    @GetMapping("/logout")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/login?salir";
    }

    /** Busca el perfil financiero (titular) del usuario; si no existe lo crea. Luego sincroniza bancos. */
    private void iniciarSesion(Usuario usuario, String documento, HttpSession session) {
        // Guardamos el token primero para que ApiClient lo envíe en las consultas de titular y sincronización
        session.setAttribute(Sesion.TOKEN, usuario.getToken());
        Titular titular;
        try {
            titular = api.get("/api/titulares/usuario/{id}", Titular.class, usuario.getId());
        } catch (ApiException e) {
            if (e.getStatus() != 404) {
                throw e;
            }
            Map<String, Object> nuevo = new HashMap<>();
            nuevo.put("usuarioId", usuario.getId());
            nuevo.put("nombre", usuario.getNombre());
            nuevo.put("email", usuario.getEmail());
            nuevo.put("documento", documento);
            titular = api.post("/api/titulares", nuevo, Titular.class);
        }
        session.setAttribute(Sesion.USUARIO_ID, usuario.getId());
        session.setAttribute(Sesion.TITULAR_ID, titular.getId());
        session.setAttribute(Sesion.NOMBRE, usuario.getNombre());
        session.setAttribute(Sesion.ROL, usuario.getRol());
        try {
            // Al entrar se traen los datos más recientes de todos los bancos
            api.post("/api/titulares/{id}/sincronizar", null, ResultadoSincronizacion[].class, titular.getId());
        } catch (ApiException ignorada) {
            // si falla, el tablero muestra los últimos datos guardados
        }
    }

    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
