package com.billetera.usuarios.dto;

import com.billetera.usuarios.entity.Usuario;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/** DTO de salida: nunca expone el hash de la contraseña. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UsuarioResponse(Long id, String nombre, String email, String rol, LocalDateTime fechaRegistro,
                              String token) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaRegistro(), null);
    }

    public static UsuarioResponse conToken(Usuario u, String token) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaRegistro(), token);
    }
}
