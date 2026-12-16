package com.billetera.usuarios.service;

import com.billetera.usuarios.dto.ActualizarUsuarioRequest;
import com.billetera.usuarios.dto.LoginRequest;
import com.billetera.usuarios.dto.RegistroRequest;
import com.billetera.usuarios.dto.UsuarioResponse;
import com.billetera.usuarios.entity.Usuario;
import com.billetera.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository repository, JwtService jwtService) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return UsuarioResponse.de(obtener(id));
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        String email = req.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con el correo " + email);
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        return UsuarioResponse.de(repository.save(u));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse login(LoginRequest req) {
        Usuario u = repository.findByEmailIgnoreCase(req.email().trim())
                .filter(x -> encoder.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return UsuarioResponse.conToken(u, jwtService.generarToken(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest req) {
        Usuario u = obtener(id);
        String email = req.email().trim().toLowerCase();
        if (!email.equalsIgnoreCase(u.getEmail()) && repository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con el correo " + email);
        }
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        if (req.password() != null && !req.password().isBlank()) {
            if (req.password().length() < 6) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La contraseña debe tener mínimo 6 caracteres");
            }
            u.setPasswordHash(encoder.encode(req.password()));
        }
        return UsuarioResponse.de(u);
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }

    private Usuario obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el usuario con id " + id));
    }
}
