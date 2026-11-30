package com.dresshop.api.dto;

import com.dresshop.api.model.Boleta;
import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(Long id, LocalDateTime fecha, Integer total,
                             String cliente, String correoCliente,
                             List<DetalleBoletaResponse> detalles) {

    public static BoletaResponse from(Boleta b) {
        return new BoletaResponse(b.getId(), b.getFecha(), b.getTotal(),
                b.getUsuario().getNombre() + " " + b.getUsuario().getApellidos(),
                b.getUsuario().getCorreo(),
                b.getDetalles().stream().map(DetalleBoletaResponse::from).toList());
    }
}