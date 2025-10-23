package org.torneo_futbol.dtos.response;

import java.util.List;

public record TorneoResponseDTO(
        Integer id,
        String nombre,
        List<Integer> equiposIds
) {
}
