package org.torneo_futbol.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record JugadorRequestDTO(
        @NotBlank
        String nombre,
        @NotBlank
        String posicion
) {
}
