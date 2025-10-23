package org.torneo_futbol.dtos.response;

public record JugadorResponseDTO(
        Integer id,
        String nombre,
        String posicion,
        Integer idEquipo
) {
}
