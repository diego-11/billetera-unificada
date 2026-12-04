package com.billetera.frontend.web;

import jakarta.servlet.http.HttpSession;

/** Datos del usuario que inició sesión, guardados en la sesión HTTP del frontend. */
public final class Sesion {

    public static final String USUARIO_ID = "usuarioId";
    public static final String TITULAR_ID = "titularId";
    public static final String NOMBRE = "nombre";
    public static final String ROL = "rol";

    private Sesion() {
    }

    public static Long titularId(HttpSession s) {
        return (Long) s.getAttribute(TITULAR_ID);
    }

    public static boolean activa(HttpSession s) {
        return s != null && s.getAttribute(TITULAR_ID) != null;
    }
}
