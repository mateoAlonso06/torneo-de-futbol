package org.torneo_futbol.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.torneo_futbol.dtos.request.TorneoRequestDTO;
import org.torneo_futbol.dtos.response.TorneoResponseDTO;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Torneo;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TorneoMapper {
    @Mapping(target = "equiposIds", expression = "java(getEquiposToIds(torneo.getEquipos()))")
    TorneoResponseDTO toResponseDTO(Torneo torneo);

    Torneo toEntity(TorneoRequestDTO torneoRequestDTO);

    default List<Integer> getEquiposToIds(List<Equipo> equipos) {
        return equipos.stream().map(Equipo::getId).toList();
    }
}
