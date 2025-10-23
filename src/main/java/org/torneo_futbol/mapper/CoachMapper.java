package org.torneo_futbol.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.torneo_futbol.dtos.request.CoachRequestDTO;
import org.torneo_futbol.dtos.response.CoachResponseDTO;
import org.torneo_futbol.model.DirectorTecnico;

@Mapper(componentModel = "spring")
public interface CoachMapper {
    @Mapping(target = "equipoId", expression = "java(directorTecnico.getEquipo() != null ? directorTecnico.getEquipo().getId() : null)")
    @Mapping(target = "equipoNombre", expression = "java(directorTecnico.getEquipo() != null ? directorTecnico.getEquipo().getNombre() : null)")
    CoachResponseDTO toDTO(DirectorTecnico directorTecnico);

    DirectorTecnico toEntity(CoachRequestDTO coachRequestDTO);
}
