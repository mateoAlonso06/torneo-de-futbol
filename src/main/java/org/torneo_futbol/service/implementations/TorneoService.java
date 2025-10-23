package org.torneo_futbol.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.request.TorneoRequestDTO;
import org.torneo_futbol.dtos.response.TorneoResponseDTO;
import org.torneo_futbol.mapper.EquipoMapper;
import org.torneo_futbol.mapper.TorneoMapper;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Torneo;
import org.torneo_futbol.repository.IEquipoRepository;
import org.torneo_futbol.repository.ITorneoRepository;
import org.torneo_futbol.service.interfaces.ITorneoService;

@Service
@RequiredArgsConstructor
public class TorneoService implements ITorneoService {
    private final ITorneoRepository torneoRepository;
    private final TorneoMapper torneoMapper;
    private final IEquipoRepository equipoRepository;

    private final int CAPACIDAD_MAXIMA_EQUIPOS = 10; // esto podria estar como info del torneo en la db
    private final EquipoMapper equipoMapper;

    @Override
    public Page<EquipoResponseDTO> getEquiposFromTorneo(Integer torneoId, Pageable pageable) {
        return torneoRepository.findEquiposByTorneoId(torneoId, pageable)
                .map(equipoMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TorneoResponseDTO> getAllTorneos(Pageable pageable) {
        return torneoRepository.findAll(pageable).map(torneoMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public TorneoResponseDTO getTorneoById(Integer id) {
        Torneo torneo = torneoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Torneo con ID:" + id + " no encontrado"));
        return torneoMapper.toResponseDTO(torneo);
    }

    @Override
    @Transactional
    public TorneoResponseDTO createTorneo(TorneoRequestDTO torneoRequestDTO) {
        Torneo torneoToSave = torneoMapper.toEntity(torneoRequestDTO);
        Torneo torneo = torneoRepository.save(torneoToSave);
        return torneoMapper.toResponseDTO(torneo);
    }

    @Override
    @Transactional
    public void deleteTorneo(Integer id) {
        if (!torneoRepository.existsById(id))
            throw new IllegalArgumentException("Torneo con ID:" + id + " no encontrado");
        torneoRepository.deleteById(id);
    }

    @Override
    public TorneoResponseDTO updateTorneo(Integer id, TorneoRequestDTO torneoRequestDTO) {
        Torneo torneoToUpdate = torneoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Torneo con ID:" + id + " no encontrado"));

        torneoToUpdate.setNombre(torneoRequestDTO.nombre());
        Torneo torneo = torneoRepository.save(torneoToUpdate);
        return torneoMapper.toResponseDTO(torneo);
    }

    @Override
    @Transactional
    public TorneoResponseDTO addEquipoToTorneo(Integer torneoId, Integer equipoId) {
        Torneo torneo = torneoRepository.findById(torneoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe torneo con ID:" + torneoId + " encontrado"));

        Equipo equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe equipo con ID: " + equipoId + " encontrado"));

        if (torneo.getEquipos().size() == CAPACIDAD_MAXIMA_EQUIPOS)
            throw new IllegalArgumentException("EL torneo alcanzo su capacidad maxima de equipos: " + CAPACIDAD_MAXIMA_EQUIPOS);

        if (torneoRepository.existsEquipoInTorneo(torneoId, equipo.getId()))
            throw new IllegalArgumentException("El equipo ya se encuentra asociado a el torneo");

        // Importante mantener actualizada la relacion bidireccional
        torneo.addEquipo(equipo);
        equipo.getTorneos().add(torneo);
        torneoRepository.save(torneo);

        return torneoMapper.toResponseDTO(torneo);
    }

    @Override
    public void removeEquipoFromTorneo(Integer torneoId, Integer equipoId) {
        Torneo torneo = torneoRepository.findById(torneoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe torneo con ID:" + torneoId + " encontrado"));

        Equipo equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe equipo con ID: " + equipoId + " encontrado"));

        if (!torneoRepository.existsEquipoInTorneo(torneoId, equipo.getId()))
            throw new IllegalArgumentException("El equipo no se encuentra asociado a el torneo");

        torneo.getEquipos().remove(equipo);
        equipo.getTorneos().remove(torneo);
        torneoRepository.save(torneo);
    }
}
