package org.torneo_futbol.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.torneo_futbol.dtos.request.JugadorRequestDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;
import org.torneo_futbol.model.Jugador;

@Mapper(componentModel = "spring")
public interface JugadorMapper {
    @Mapping(target = "idEquipo", source = "equipo.id")
    JugadorResponseDTO toDTO(Jugador jugador);

    Jugador toEntity(JugadorRequestDTO  jugadorRequestDTO);
}
