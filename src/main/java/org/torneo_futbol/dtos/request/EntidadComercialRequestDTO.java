package org.torneo_futbol.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record EntidadComercialRequestDTO(
        @NotBlank
        String nombre
) {
}
