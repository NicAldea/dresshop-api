package com.dresshop.api.dto;

import com.dresshop.api.model.DetalleBoleta;

public record DetalleBoletaResponse(Long productoId, String code, String name,
                                    Integer cantidad, Integer precioUnitario, Integer subtotal) {

    public static DetalleBoletaResponse from(DetalleBoleta d) {
        return new DetalleBoletaResponse(d.getProducto().getId(), d.getProducto().getCode(),
                d.getProducto().getName(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
    }
}