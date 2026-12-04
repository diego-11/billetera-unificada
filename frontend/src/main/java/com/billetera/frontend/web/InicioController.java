package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.ResultadoSincronizacion;
import com.billetera.frontend.dto.Resumen;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/** Tablero principal: saldo consolidado, gastos del mes, presupuestos y alertas. */
@Controller
public class InicioController {

    private final ApiClient api;

    public InicioController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/")
    public String inicio(HttpSession session, Model model) {
        model.addAttribute("activo", "inicio");
        try {
            model.addAttribute("r", api.get("/api/titulares/{id}/resumen", Resumen.class, Sesion.titularId(session)));
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("r", new Resumen());
        }
        return "inicio";
    }

    /** Sincroniza todas las cuentas. Si un banco está caído, los demás se sincronizan igual. */
    @PostMapping("/sincronizar")
    public String sincronizar(@RequestParam(defaultValue = "/") String volver, HttpSession session,
                              RedirectAttributes flash) {
        try {
            ResultadoSincronizacion[] resultados = api.post("/api/titulares/{id}/sincronizar", null,
                    ResultadoSincronizacion[].class, Sesion.titularId(session));
            List<String> ok = new ArrayList<>();
            List<String> fallas = new ArrayList<>();
            for (ResultadoSincronizacion r : resultados) {
                if ("OK".equals(r.getEstado())) {
                    ok.add(r.getBancoNombre() + " (" + r.getMovimientosNuevos() + " movimientos nuevos)");
                } else {
                    fallas.add(r.getMensaje());
                }
            }
            if (!ok.isEmpty()) {
                flash.addFlashAttribute("mensaje", "Sincronizado: " + String.join(", ", ok));
            }
            if (!fallas.isEmpty()) {
                flash.addFlashAttribute("avisos", fallas);
            }
            if (resultados.length == 0) {
                flash.addFlashAttribute("mensaje", "No tienes cuentas vinculadas para sincronizar.");
            }
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + (volver.startsWith("/") ? volver : "/");
    }
}
