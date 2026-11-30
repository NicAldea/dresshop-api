package com.dresshop.api.dto;

import com.dresshop.api.model.Usuario;

public record UsuarioResponse(Long id, String run, String nombre, String apellidos, String correo,
                              String region, String comuna, String direccion, String role) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getRegion(), u.getComuna(), u.getDireccion(), u.getRole().name().toLowerCase());
    }
}