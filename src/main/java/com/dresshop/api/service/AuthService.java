package com.dresshop.api.service;

import com.dresshop.api.dto.AuthResponse;
import com.dresshop.api.dto.LoginRequest;
import com.dresshop.api.dto.RegisterRequest;
import com.dresshop.api.dto.UsuarioResponse;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.model.Role;
import com.dresshop.api.model.Usuario;
import com.dresshop.api.repository.UsuarioRepository;
import com.dresshop.api.security.JwtService;
import com.dresshop.api.util.RunValidator;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String run = request.run().trim().toUpperCase();
        String correo = request.correo().trim().toLowerCase();

        if (!RunValidator.esValido(run)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El RUN no es válido");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        if (usuarioRepository.existsByRun(run)) {
            throw new ApiException(HttpStatus.CONFLICT, "El RUN ya está registrado");
        }

        Usuario usuario = new Usuario(run, request.nombre().trim(), request.apellidos().trim(), correo,
                passwordEncoder.encode(request.password()),
                request.region(), request.comuna(), request.direccion().trim(), Role.CLIENTE);
        usuarioRepository.save(usuario);
        return crearRespuesta(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String correo = request.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        return crearRespuesta(usuario);
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        String token = jwtService.generateToken(usuario.getCorreo(), usuario.getRole().name());
        return new AuthResponse(token, UsuarioResponse.from(usuario));
    }
}