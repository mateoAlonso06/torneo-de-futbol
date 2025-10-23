package org.torneo_futbol.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record TorneoRequestDTO(
        @NotBlank
        String nombre
) {
}
