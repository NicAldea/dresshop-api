package com.dresshop.api.service;

import com.dresshop.api.dto.AuthResponse;
import com.dresshop.api.dto.LoginRequest;
import com.dresshop.api.dto.RegisterRequest;
import com.dresshop.api.exception.ApiException;
import com.dresshop.api.model.Role;
import com.dresshop.api.model.Usuario;
import com.dresshop.api.repository.UsuarioRepository;
import com.dresshop.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService service;

    private RegisterRequest registro(String run, String correo) {
        return new RegisterRequest(run, "Nuevo", "Cliente Prueba", correo, "clave123",
                "Región Metropolitana", "Quilicura", "Calle Falsa 123");
    }

    private Usuario comprador() {
        return new Usuario("123456785", "Comprador", "Demo", "comprador@gmail.com", "HASH",
                "Región Metropolitana", "Quilicura", "Calle Demo 123", Role.CLIENTE);
    }

    @Test
    void register_creaClienteConPasswordEncriptadaYDevuelveToken() {
        when(usuarioRepository.existsByCorreo("nuevo@gmail.com")).thenReturn(false);
        when(usuarioRepository.existsByRun("123456785")).thenReturn(false);
        when(passwordEncoder.encode("clave123")).thenReturn("HASH-BCRYPT");
        when(jwtService.generateToken("nuevo@gmail.com", "CLIENTE")).thenReturn("token-de-prueba");

        AuthResponse respuesta = service.register(registro("123456785", "Nuevo@gmail.com"));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(guardado.capture());
        assertEquals("HASH-BCRYPT", guardado.getValue().getPassword());
        assertEquals(Role.CLIENTE, guardado.getValue().getRole());
        assertEquals("token-de-prueba", respuesta.token());
        assertEquals("cliente", respuesta.usuario().role());
    }

    @Test
    void register_conRunInvalido_lanza400() {
        ApiException ex = assertThrows(ApiException.class,
                () -> service.register(registro("123456789", "nuevo@gmail.com")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void register_conCorreoRepetido_lanza409() {
        when(usuarioRepository.existsByCorreo("comprador@gmail.com")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.register(registro("123456785", "comprador@gmail.com")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void login_conPasswordIncorrecta_lanza401YNoCreaToken() {
        when(usuarioRepository.findByCorreo("comprador@gmail.com")).thenReturn(Optional.of(comprador()));
        when(passwordEncoder.matches("mala", "HASH")).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.login(new LoginRequest("comprador@gmail.com", "mala")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        verify(jwtService, never()).generateToken(any(), any());
    }

    @Test
    void login_correcto_devuelveTokenConElRolDelUsuario() {
        when(usuarioRepository.findByCorreo("comprador@gmail.com")).thenReturn(Optional.of(comprador()));
        when(passwordEncoder.matches("compra123", "HASH")).thenReturn(true);
        when(jwtService.generateToken("comprador@gmail.com", "CLIENTE")).thenReturn("token-valido");

        AuthResponse respuesta = service.login(new LoginRequest(" Comprador@gmail.com ", "compra123"));

        assertEquals("token-valido", respuesta.token());
        assertEquals("comprador@gmail.com", respuesta.usuario().correo());
    }
}