package org.torneo_futbol.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.torneo_futbol.dtos.request.EntidadComercialRequestDTO;
import org.torneo_futbol.dtos.response.EntidadComercialResponseDTO;
import org.torneo_futbol.model.EntidadComercial;
import org.torneo_futbol.model.Equipo;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EntidadComercialMapper {
    @Mapping(target = "equiposId", expression = "java(equipoToIds(ec.getEquipos()))")
    EntidadComercialResponseDTO toDTO(EntidadComercial ec);

    EntidadComercial toEntity(EntidadComercialRequestDTO dto);

    default List<Integer> equipoToIds(List<Equipo> equipos) {
        return equipos.stream().map(Equipo::getId).toList();
    }
}
