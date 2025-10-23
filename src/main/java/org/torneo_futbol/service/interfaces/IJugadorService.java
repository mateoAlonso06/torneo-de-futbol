package org.torneo_futbol.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.torneo_futbol.dtos.request.JugadorRequestDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;

public interface IJugadorService {
    Page<JugadorResponseDTO> getAllJugadores(Pageable pageable);

    JugadorResponseDTO addJugador(JugadorRequestDTO jugadorRequestDTO);

    void deleteJugador(Integer id);

    JugadorResponseDTO getJugadorById(Integer id);

    JugadorResponseDTO updateJugador(Integer id, JugadorRequestDTO jugadorRequestDTO);
}
