package org.torneo_futbol.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.torneo_futbol.dtos.request.EquipoRequestDTO;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;
import org.torneo_futbol.mapper.EquipoMapper;
import org.torneo_futbol.mapper.JugadorMapper;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Jugador;
import org.torneo_futbol.repository.IEquipoRepository;
import org.torneo_futbol.repository.IJugadorRepository;
import org.torneo_futbol.service.interfaces.IEquipoService;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class EquipoService implements IEquipoService {
    private final IEquipoRepository equipoRepository;
    private final IJugadorRepository jugadorRepository;
    private final EquipoMapper equipoMapper;
    private final JugadorMapper jugadorMapper;

    @Override
    public Page<EquipoResponseDTO> getEquipos(Pageable pageable) {
        return equipoRepository.findAll(pageable).map(equipoMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JugadorResponseDTO> getJugadoresByEquipoId(Integer equipoId, Pageable pageable) {
        Equipo equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con ID: " + equipoId + " no encontrado"));

        return equipoRepository.findJugadoresByEquipo(equipoId, pageable).map(jugadorMapper::toDTO);
    }

    /**
     * Obtiene un equipo por su ID, incluyendo todas sus relaciones (jugadores, torneos, entidad comercial y director técnico).
     *
     * @param id ID del equipo a buscar
     * @return DTO de respuesta del equipo
     * @throws IllegalArgumentException si no se encuentra el equipo
     */
    @Override
    @Transactional(readOnly = true)
    public EquipoResponseDTO getEquipoById(Integer id) {
        Equipo equipo = equipoRepository.findByIdWithAllRelations(id)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con ID: " + id + " no encontrado"));
        return equipoMapper.toDTO(equipo);
    }

    /**
     * Obtiene un equipo por su nombre, incluyendo todas su relaciones (jugadores, torneos, entidad comerciales y director técnico).
     *
     * @param name Nombre del equipo a buscar
     * @return DTO de respuesta del equipo
     * @throws IllegalArgumentException si no se encuentra el equipo
     */
    @Override
    @Transactional(readOnly = true)
    public EquipoResponseDTO getEquipoByName(String name) {
        Equipo equipo = equipoRepository.findByNombre(name)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con nombre: " + name + " no encontrado"));
        return equipoMapper.toDTO(equipo);
    }

    /**
     * Crea un nuevo equipo a partir de un DTO de solicitud.
     *
     * @param equipo DTO de solicitud con los datos del equipo a crear
     * @return DTO de respuesta del equipo creado
     */
    @Override
    @Transactional
    public EquipoResponseDTO createEquipo(EquipoRequestDTO equipo) {
        Equipo equipoToSave = equipoMapper.toEntity(equipo);
        Equipo savedEquipo = equipoRepository.save(equipoToSave);
        return equipoMapper.toDTO(savedEquipo);
    }

    /**
     * Actualiza los datos de un equipo existente.
     *
     * @param id     ID del equipo a actualizar
     * @param equipo DTO de solicitud con los nuevos datos
     * @return DTO de respuesta del equipo actualizado
     * @throws IllegalArgumentException si no se encuentra el equipo
     */
    @Override
    @Transactional
    public EquipoResponseDTO updateEquipo(Integer id, EquipoRequestDTO equipo) {
        Equipo equipoToUpdate = equipoRepository.findByIdWithAllRelations(id)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con ID: " + id + " no encontrado"));

        equipoToUpdate.setNombre(equipo.nombre());
        Equipo updatedEquipo = equipoRepository.save(equipoToUpdate);
        return equipoMapper.toDTO(updatedEquipo);
    }

    /**
     * Elimina un equipo por su ID, validando que no tenga jugadores ni director técnico asociados.
     *
     * @param id ID del equipo a eliminar
     * @throws IllegalArgumentException si no se encuentra el equipo
     * @throws IllegalStateException    si el equipo tiene jugadores o director técnico asociados
     */
    @Override
    @Transactional
    public void deleteEquipo(Integer id) {
        Equipo equipo = equipoRepository.findByIdWithAllRelations(id)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con ID: " + id + " no encontrado"));

        // que sucede si el equipo tiene jugadores asociados
        if (!equipo.getJugadores().isEmpty())
            throw new IllegalStateException("No se puede eliminar el equipo con ID: " + id + " porque tiene jugadores asociados");

        if (equipo.getDirectorTecnico() != null)
            throw new IllegalStateException("No se puede eliminar el equipo con ID: " + id + " porque tiene un director tecnico asociado" + equipo.getDirectorTecnico().getId());

        equipoRepository.delete(equipo);
    }

    /**
     * Agrega un jugador a un equipo, validando que no exceda la capacidad máxima y que haya al menos un arquero.
     *
     * @param equipoId  ID del equipo al que se agregará el jugador
     * @param jugadorId ID del jugador a agregar
     * @return DTO de respuesta del equipo actualizado
     * @throws IllegalArgumentException si no se encuentra el equipo o el jugador, o si se violan las reglas de negocio
     * @throws IllegalStateException    si el jugador ya pertenece a un equipo
     */
    @Override
    @Transactional
    public EquipoResponseDTO addJugadorToEquipo(Integer equipoId, Integer jugadorId) {
        Equipo equipo = equipoRepository.findByIdWithAllRelations(equipoId)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con ID: " + equipoId + " no encontrado"));

        Jugador jugador = jugadorRepository.findById(jugadorId)
                .orElseThrow(() -> new IllegalArgumentException("Jugador con ID: " + jugadorId + " no encontrado"));

        // Si el jugador ya tiene un equipo compruebo segun el caso si devuelve un mensaje u otro
        if (jugador.getEquipo() != null) {
            if (jugador.getEquipo().getId().equals(equipoId))
                throw new IllegalStateException("El jugador con ID: " + jugadorId + " ya pertenece al equipo con ID: " + equipoId);
            else
                throw new IllegalStateException("El jugador con ID: " + jugadorId + " ya pertenece a otro equipo con ID: " + jugador.getEquipo().getId());
        }

        // Logica de negocio: un equipo no puede tener mas de 10 jugadores
        Set<Jugador> jugadores = equipo.getJugadores();
        int sizeJugadores = jugadores.size();

        final int CAPACIDAD_MAXIMA_EQUIPO = 10;
        if (sizeJugadores < CAPACIDAD_MAXIMA_EQUIPO) {
            // Tengo que asegurarme que el equipo contenga almenos 1 arquero
            if ((sizeJugadores == (CAPACIDAD_MAXIMA_EQUIPO - 1)) && jugadores.stream().noneMatch(j -> j.getPosicion().equalsIgnoreCase("arquero"))) {
                throw new IllegalArgumentException("EL equipo cuenta lleno todos los cupos menos el de arquero");
            }
        } else {
            throw new IllegalArgumentException("El equipo ya excedio la capacidad máxima de jugadores");
        }

        equipo.getJugadores().add(jugador);
        jugador.setEquipo(equipo);
        jugadorRepository.save(jugador);

        return equipoMapper.toDTO(equipo);
    }

    /**
     * Elimina un jugador de un equipo, validando que pertenezca al equipo indicado.
     *
     * @param equipoId  ID del equipo del que se eliminará el jugador
     * @param jugadorId ID del jugador a eliminar
     * @throws IllegalArgumentException si no se encuentra el equipo o el jugador
     * @throws IllegalStateException    si el jugador no pertenece al equipo indicado
     */
    @Override
    @Transactional
    public void deleteJugadorFromEquipo(Integer equipoId, Integer jugadorId) {
        Equipo equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new IllegalArgumentException("Equipo con ID: " + equipoId + " no encontrado"));

        Jugador jugador = jugadorRepository.findById(jugadorId)
                .orElseThrow(() -> new IllegalArgumentException("Jugador con ID: " + jugadorId + " no encontrado"));

        if (jugador.getEquipo() == null)
            throw new IllegalStateException("El jugador con ID: " + jugadorId + " no pertenece a ningun equipo");

        if (!jugador.getEquipo().getId().equals(equipoId))
            throw new IllegalStateException("El jugador con ID: " + jugadorId + " no pertenece al equipo con ID: " + equipoId);

        equipo.getJugadores().remove(jugador);
        jugador.setEquipo(null);
        jugadorRepository.save(jugador);
    }
}
