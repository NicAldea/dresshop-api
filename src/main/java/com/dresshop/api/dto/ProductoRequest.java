package com.dresshop.api.dto;

import jakarta.validation.constraints.*;

public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código admite máximo 20 caracteres")
        String code,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
        String name,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        Integer price,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock,

        @NotNull(message = "El stock crítico es obligatorio")
        @PositiveOrZero(message = "El stock crítico no puede ser negativo")
        Integer criticalStock,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @Size(max = 255)
        String image,

        @Size(max = 500, message = "La descripción admite máximo 500 caracteres")
        String description
) {}