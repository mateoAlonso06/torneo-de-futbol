package org.torneo_futbol.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.torneo_futbol.dtos.request.CoachRequestDTO;
import org.torneo_futbol.dtos.response.CoachResponseDTO;

public interface IDirectorTecnicoService {
    Page<CoachResponseDTO> getCoaches(Pageable pageable);

    CoachResponseDTO getCoachById(Integer id);

    CoachResponseDTO createCoach(CoachRequestDTO coachRequestDTO);

    void deleteCoach(Integer id);

    CoachResponseDTO updateCoach(Integer id, CoachRequestDTO coachRequestDTO);

    CoachResponseDTO asignarCoachAEquipo(Integer idCoach, Integer idEquipo);

    void eliminarCoachDeEquipo(Integer idCoach, Integer idEquipo);
}
