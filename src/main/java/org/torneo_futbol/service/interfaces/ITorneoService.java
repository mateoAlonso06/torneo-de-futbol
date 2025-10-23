package org.torneo_futbol.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.request.TorneoRequestDTO;
import org.torneo_futbol.dtos.response.TorneoResponseDTO;

public interface ITorneoService {
    Page<EquipoResponseDTO> getEquiposFromTorneo(Integer torneoId, Pageable pageable);

    Page<TorneoResponseDTO> getAllTorneos(Pageable pageable);

    TorneoResponseDTO getTorneoById(Integer id);

    TorneoResponseDTO createTorneo(TorneoRequestDTO torneoRequestDTO);

    void deleteTorneo(Integer id);

    TorneoResponseDTO updateTorneo(Integer id, TorneoRequestDTO torneoRequestDTO);

    TorneoResponseDTO addEquipoToTorneo(Integer torneoId, Integer equipoId);

    void removeEquipoFromTorneo(Integer torneoId, Integer equipoId);
}
