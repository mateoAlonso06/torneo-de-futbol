package org.torneo_futbol.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.torneo_futbol.dtos.request.EquipoRequestDTO;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;

public interface IEquipoService {
    Page<EquipoResponseDTO> getEquipos(Pageable pageable);

    Page<JugadorResponseDTO> getJugadoresByEquipoId(Integer equipoId, Pageable pageable);

    EquipoResponseDTO getEquipoById(Integer id);

    EquipoResponseDTO getEquipoByName(String name);

    EquipoResponseDTO createEquipo(EquipoRequestDTO equipo);

    EquipoResponseDTO updateEquipo(Integer id, EquipoRequestDTO equipo);

    void deleteEquipo(Integer id);

    EquipoResponseDTO addJugadorToEquipo(Integer equipoId, Integer jugadorId);

    void deleteJugadorFromEquipo(Integer equipoId, Integer jugadorId);
}
