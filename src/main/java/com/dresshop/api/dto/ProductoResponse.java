package com.dresshop.api.dto;

import com.dresshop.api.model.Producto;

public record ProductoResponse(
        Long id,
        String code,
        String name,
        Integer price,
        Integer stock,
        Integer criticalStock,
        boolean stockCritico,
        Long categoriaId,
        String category,
        String image,
        String description
) {

    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getCode(), p.getName(), p.getPrice(),
                p.getStock(), p.getCriticalStock(),
                p.getStock() <= p.getCriticalStock(),
                p.getCategoria().getId(), p.getCategoria().getNombre(),
                p.getImage(), p.getDescription());
    }
}