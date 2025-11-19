package org.torneo_futbol.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.torneo_futbol.dtos.request.EquipoRequestDTO;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Jugador;
import org.torneo_futbol.model.Torneo;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface EquipoMapper {
    @Mapping(target = "entidadComercialId", expression = "java(equipo.getEntidadComercial() != null ? equipo.getEntidadComercial().getId() : null)")
    @Mapping(target = "directorTecnicoId", expression = "java(equipo.getDirectorTecnico() != null ? equipo.getDirectorTecnico().getId() : null)")
    @Mapping(target = "jugadoresIds", expression = "java(jugadoresToIds(equipo.getJugadores()))")
    @Mapping(target = "torneosIds", expression = "java(torneosToIds(equipo.getTorneos()))")
    EquipoResponseDTO toDTO(Equipo equipo);

    @Mapping(target = "jugadores", ignore = true)
    @Mapping(target = "torneos", ignore = true)
    Equipo toEntity(EquipoRequestDTO equipoRequestDTO);

    // Convierte un Set de Jugador a un Set de IDs
    default Set<Integer> jugadoresToIds(Set<Jugador> jugadores) {
        return jugadores.stream()
                .map(Jugador::getId)
                .collect(Collectors.toSet());
    }

    // Convierte un Set de Torneo a un Set de IDs
    default Set<Integer> torneosToIds(Set<Torneo> torneos) {
        return torneos.stream()
                .map(Torneo::getId)
                .collect(Collectors.toSet());
    }
}
