package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.Banco;
import com.billetera.frontend.dto.Cuenta;
import com.billetera.frontend.dto.ResultadoSincronizacion;
import com.billetera.frontend.dto.VincularForm;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Cuentas vinculadas: listar, vincular, editar alias, sincronizar y desvincular. */
@Controller
@RequestMapping("/cuentas")
public class CuentaWebController {

    private static final ParameterizedTypeReference<List<Cuenta>> CUENTAS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Banco>> BANCOS = new ParameterizedTypeReference<>() {
    };

    private final ApiClient api;

    public CuentaWebController(ApiClient api) {
        this.api = api;
    }

    @ModelAttribute("activo")
    public String activo() {
        return "cuentas";
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        if (!model.containsAttribute("form")) {
            VincularForm form = new VincularForm();
            model.addAttribute("form", form);
        }
        cargarListas(session, model);
        return "cuentas/lista";
    }

    @PostMapping("/vincular")
    public String vincular(@ModelAttribute("form") VincularForm form, HttpSession session, Model model,
                           RedirectAttributes flash) {
        Map<String, Object> req = new HashMap<>();
        req.put("titularId", Sesion.titularId(session));
        req.put("bancoId", form.getBancoId());
        req.put("numeroCuenta", form.getNumeroCuenta() == null ? "" : form.getNumeroCuenta().trim());
        req.put("alias", form.getAlias());
        req.put("consentimiento", form.isConsentimiento());
        try {
            Cuenta c = api.post("/api/cuentas", req, Cuenta.class);
            flash.addFlashAttribute("mensaje", "Cuenta " + c.getNumeroEnmascarado() + " de " + c.getBancoNombre()
                    + " vinculada. Se importaron sus movimientos.");
            return "redirect:/cuentas";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            cargarListas(session, model);
            return "cuentas/lista";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes flash) {
        try {
            model.addAttribute("cuenta", propia(id, session));
            return "cuentas/editar";
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/cuentas";
        }
    }

    @PostMapping("/editar/{id}")
    public String guardarAlias(@PathVariable Long id, @RequestParam String alias, HttpSession session,
                               RedirectAttributes flash) {
        try {
            propia(id, session);
            api.put("/api/cuentas/{id}", Map.of("alias", alias), Cuenta.class, id);
            flash.addFlashAttribute("mensaje", "Cuenta actualizada correctamente");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cuentas";
    }

    @PostMapping("/{id}/sincronizar")
    public String sincronizar(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        try {
            propia(id, session);
            ResultadoSincronizacion r = api.post("/api/cuentas/{id}/sincronizar", null,
                    ResultadoSincronizacion.class, id);
            if ("OK".equals(r.getEstado())) {
                flash.addFlashAttribute("mensaje", r.getBancoNombre() + " sincronizado: "
                        + r.getMovimientosNuevos() + " movimientos nuevos");
            } else {
                flash.addFlashAttribute("avisos", List.of(r.getMensaje()));
            }
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cuentas";
    }

    @PostMapping("/{id}/eliminar")
    public String desvincular(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        try {
            Cuenta c = propia(id, session);
            api.delete("/api/cuentas/{id}", id);
            flash.addFlashAttribute("mensaje", "Cuenta " + c.getNumeroEnmascarado() + " de " + c.getBancoNombre()
                    + " desvinculada. Se eliminaron sus datos importados.");
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cuentas";
    }

    /** Verifica que la cuenta pertenezca al usuario de la sesión. */
    private Cuenta propia(Long id, HttpSession session) {
        Cuenta c = api.get("/api/cuentas/{id}", Cuenta.class, id);
        if (!c.getTitularId().equals(Sesion.titularId(session))) {
            throw new ApiException(403, "Esa cuenta no te pertenece");
        }
        return c;
    }

    private void cargarListas(HttpSession session, Model model) {
        try {
            model.addAttribute("cuentas", api.get("/api/cuentas?titularId={t}", CUENTAS, Sesion.titularId(session)));
            model.addAttribute("bancos", api.get("/api/bancos", BANCOS).stream().filter(Banco::isActivo).toList());
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cuentas", List.of());
            model.addAttribute("bancos", List.of());
        }
    }
}
