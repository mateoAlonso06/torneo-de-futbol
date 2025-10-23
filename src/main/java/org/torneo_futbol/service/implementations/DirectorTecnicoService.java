package org.torneo_futbol.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.torneo_futbol.dtos.request.CoachRequestDTO;
import org.torneo_futbol.dtos.response.CoachResponseDTO;
import org.torneo_futbol.mapper.CoachMapper;
import org.torneo_futbol.model.DirectorTecnico;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.repository.ICoachRepository;
import org.torneo_futbol.repository.IEquipoRepository;
import org.torneo_futbol.service.interfaces.IDirectorTecnicoService;

@Service
@RequiredArgsConstructor
public class DirectorTecnicoService implements IDirectorTecnicoService {
    private final ICoachRepository coachRepository;
    private final CoachMapper coachMapper;
    private final IEquipoRepository equipoRepository;

    @Override
    public Page<CoachResponseDTO> getCoaches(Pageable pageable) {
        // Utilizo un metodo custom en el repositorio para evitar n+1 problem
        return coachRepository.findAllWithEquipo(pageable).map(coachMapper::toDTO);
    }

    @Override
    public CoachResponseDTO getCoachById(Integer id) {
        DirectorTecnico dt = coachRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe DT con ID: " + id));

        return coachMapper.toDTO(dt);
    }

    @Override
    public CoachResponseDTO createCoach(CoachRequestDTO coachRequestDTO) {
        DirectorTecnico dt = coachMapper.toEntity(coachRequestDTO);
        DirectorTecnico savedDt = coachRepository.save(dt);
        return coachMapper.toDTO(savedDt);
    }

    @Override
    public void deleteCoach(Integer id) {
        DirectorTecnico dt = coachRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe DT con ID: " + id));

        if (dt.getEquipo() != null)
            throw new IllegalArgumentException("No se puede eliminar el DT porque tiene un equipo asignado");

        coachRepository.delete(dt);
    }

    @Override
    public CoachResponseDTO updateCoach(Integer id, CoachRequestDTO coachRequestDTO) {
        DirectorTecnico dtToUpdate = coachRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe DT con ID: " + id));

        dtToUpdate.setNombre(coachRequestDTO.nombre());
        dtToUpdate.setSalario(coachRequestDTO.salario());
        dtToUpdate.setFechaContratacion(coachRequestDTO.fechaContratacion());

        DirectorTecnico updatedDt = coachRepository.save(dtToUpdate);
        return coachMapper.toDTO(updatedDt);
    }

    @Override
    public CoachResponseDTO asignarCoachAEquipo(Integer idCoach, Integer idEquipo) {
        DirectorTecnico dt = coachRepository.findById(idCoach)
                .orElseThrow(() -> new IllegalArgumentException("No existe DT con ID: " + idCoach));

        if (dt.getEquipo() != null)
            throw new IllegalArgumentException("El DT ya tiene un equipo asignado");

        Equipo equipo = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new IllegalArgumentException("No existe equipo con ID: " + idEquipo));

        if (equipo.getDirectorTecnico() != null)
            throw new IllegalArgumentException("El equipo ya tiene un DT asignado");

        // Asignar ambos lados de la relación
        dt.setEquipo(equipo);
        equipo.setDirectorTecnico(dt);

        DirectorTecnico savedDt = coachRepository.save(dt);
        return coachMapper.toDTO(savedDt);
    }

    @Override
    public void eliminarCoachDeEquipo(Integer idCoach, Integer idEquipo) {
        DirectorTecnico dt = coachRepository.findById(idCoach)
                .orElseThrow(() -> new IllegalArgumentException("No existe DT con ID: " + idCoach));

        Equipo equipo = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new IllegalArgumentException("No existe equipo con ID: " + idEquipo));

        if (dt.getEquipo() == null || !dt.getEquipo().getId().equals(idEquipo))
            throw new IllegalArgumentException("El DT no está asignado a ese equipo");

        if (equipo.getDirectorTecnico() == null || !equipo.getDirectorTecnico().getId().equals(idCoach))
            throw new IllegalArgumentException("El equipo no tiene asignado a ese DT");

        dt.setEquipo(null);
        equipo.setDirectorTecnico(null);
        coachRepository.save(dt);
    }
}
