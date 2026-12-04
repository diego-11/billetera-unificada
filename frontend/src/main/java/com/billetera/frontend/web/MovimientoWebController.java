package com.billetera.frontend.web;

import com.billetera.frontend.cliente.ApiClient;
import com.billetera.frontend.cliente.ApiException;
import com.billetera.frontend.dto.Cuenta;
import com.billetera.frontend.dto.Movimiento;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** Movimientos unificados de todos los bancos, con filtros. */
@Controller
@RequestMapping("/movimientos")
public class MovimientoWebController {

    private static final ParameterizedTypeReference<List<Movimiento>> MOVIMIENTOS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Cuenta>> CUENTAS = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<String>> TEXTOS = new ParameterizedTypeReference<>() {
    };

    private final ApiClient api;

    public MovimientoWebController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long cuentaId,
                         @RequestParam(required = false) String categoria,
                         @RequestParam(required = false) String mes,
                         @RequestParam(required = false) String tipo,
                         HttpSession session, Model model) {
        if (mes == null) {
            mes = YearMonth.now().toString(); // por defecto, el mes actual
        }
        Long titularId = Sesion.titularId(session);
        // Los valores vacíos llegan al backend como "no filtrar"
        String uri = "/api/movimientos?titularId={t}&cuentaId={c}&categoria={cat}&mes={m}&tipo={tipo}";
        Object[] valores = {titularId, cuentaId == null ? "" : cuentaId, texto(categoria), texto(mes), texto(tipo)};

        model.addAttribute("activo", "movimientos");
        model.addAttribute("filtro", Map.of(
                "cuentaId", cuentaId == null ? "" : cuentaId.toString(),
                "categoria", categoria == null ? "" : categoria,
                "mes", mes,
                "tipo", tipo == null ? "" : tipo));
        try {
            List<Movimiento> movimientos = api.get(uri, MOVIMIENTOS, valores);
            BigDecimal ingresos = movimientos.stream().map(Movimiento::getMonto)
                    .filter(m -> m.signum() > 0).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal egresos = movimientos.stream().map(Movimiento::getMonto)
                    .filter(m -> m.signum() < 0).reduce(BigDecimal.ZERO, BigDecimal::add).negate();
            model.addAttribute("movimientos", movimientos);
            model.addAttribute("ingresos", ingresos);
            model.addAttribute("egresos", egresos);
            model.addAttribute("cuentas", api.get("/api/cuentas?titularId={t}", CUENTAS, titularId));
            model.addAttribute("categorias", api.get("/api/categorias", TEXTOS));
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("movimientos", List.of());
            model.addAttribute("ingresos", BigDecimal.ZERO);
            model.addAttribute("egresos", BigDecimal.ZERO);
            model.addAttribute("cuentas", List.of());
            model.addAttribute("categorias", List.of());
        }
        return "movimientos/lista";
    }

    /** Corregir la categoría asignada automáticamente a un movimiento. */
    @PostMapping("/{id}/categoria")
    public String cambiarCategoria(@PathVariable Long id, @RequestParam String categoria,
                                   @RequestParam(defaultValue = "/movimientos") String volver,
                                   RedirectAttributes flash) {
        try {
            api.put("/api/movimientos/{id}/categoria", Map.of("categoria", categoria), Movimiento.class, id);
            flash.addFlashAttribute("mensaje", "Categoría actualizada a " + categoria);
        } catch (ApiException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + (volver.startsWith("/movimientos") ? volver : "/movimientos");
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
