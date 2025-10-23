package org.torneo_futbol.dtos.response;

import java.util.List;

public record EntidadComercialResponseDTO(
        Integer id,
        String nombre,
        List<Integer> equiposId
) {
}
