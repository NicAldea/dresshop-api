package com.dresshop.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record BoletaRequest(
        @NotEmpty(message = "El carrito está vacío")
        @Valid
        List<BoletaItemRequest> items
) {}