package com.billetera.usuarios.dto;

import com.billetera.usuarios.entity.Usuario;

import java.time.LocalDateTime;

/** DTO de salida: nunca expone el hash de la contraseña. */
public record UsuarioResponse(Long id, String nombre, String email, String rol, LocalDateTime fechaRegistro) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaRegistro());
    }
}
