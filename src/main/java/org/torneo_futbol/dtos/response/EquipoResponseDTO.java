package org.torneo_futbol.dtos.response;

import java.util.Set;

public record EquipoResponseDTO(
    Integer id,
    String nombre,
    Set<Integer> jugadoresIds,
    Set<Integer> torneosIds,
    Integer entidadComercialId,
    Integer directorTecnicoId
) {
}
