package com.billetera.frontend.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos disponibles en todas las vistas (nombre del usuario para el menú). */
@ControllerAdvice
public class DatosGlobales {

    @ModelAttribute("usuarioNombre")
    public String usuarioNombre(HttpSession session) {
        Object nombre = session.getAttribute(Sesion.NOMBRE);
        return nombre == null ? null : nombre.toString();
    }

    @ModelAttribute("esAdmin")
    public boolean esAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute(Sesion.ROL));
    }
}
