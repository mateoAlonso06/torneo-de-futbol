package org.torneo_futbol.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.torneo_futbol.dtos.request.JugadorRequestDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;
import org.torneo_futbol.mapper.JugadorMapper;
import org.torneo_futbol.model.Jugador;
import org.torneo_futbol.repository.IJugadorRepository;
import org.torneo_futbol.service.interfaces.IJugadorService;

@Service
@RequiredArgsConstructor
public class JugadorService implements IJugadorService {
    private final IJugadorRepository jugadorRepository;
    private final JugadorMapper jugadorMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<JugadorResponseDTO> getAllJugadores(org.springframework.data.domain.Pageable pageable) {
        return jugadorRepository.findAll(pageable).map(jugadorMapper::toDTO);
    }

    @Override
    @Transactional
    public JugadorResponseDTO addJugador(JugadorRequestDTO jugadorRequestDTO) {
        Jugador entity = jugadorMapper.toEntity(jugadorRequestDTO);
        return jugadorMapper.toDTO(jugadorRepository.save(entity));
    }

    @Override
    @Transactional
    public void deleteJugador(Integer id) {
        Jugador jugador = jugadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el jugador con ID: " + id));

        if (jugador.getEquipo() != null)
            throw new IllegalArgumentException("Debe desligar primero el jugador del equipo asociado: ("
                    + jugador.getEquipo().getNombre() + ", ID = " + jugador.getEquipo().getId() + ")");

        jugadorRepository.delete(jugador);
    }

    @Override
    @Transactional
    public JugadorResponseDTO updateJugador(Integer id, JugadorRequestDTO jugadorRequestDTO) {
        Jugador jugador = jugadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe jugador con ID: "+ id));

        jugador.setNombre(jugadorRequestDTO.nombre());
        jugador.setPosicion(jugadorRequestDTO.posicion());

        return jugadorMapper.toDTO(jugadorRepository.save(jugador));
    }

    @Override
    @Transactional(readOnly = true)
    public JugadorResponseDTO getJugadorById(Integer id) {
        Jugador jugador = jugadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el jugador con ID: " + id));

        return jugadorMapper.toDTO(jugador);
    }
}
