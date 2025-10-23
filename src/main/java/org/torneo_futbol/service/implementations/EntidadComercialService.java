package org.torneo_futbol.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.torneo_futbol.dtos.request.EntidadComercialRequestDTO;
import org.torneo_futbol.dtos.response.EntidadComercialResponseDTO;
import org.torneo_futbol.mapper.EntidadComercialMapper;
import org.torneo_futbol.model.EntidadComercial;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.repository.IEntidadComercialRepository;
import org.torneo_futbol.repository.IEquipoRepository;
import org.torneo_futbol.service.interfaces.IEntidadComercialService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntidadComercialService implements IEntidadComercialService {
    private final IEntidadComercialRepository entidadComercialRepository;
    private final IEquipoRepository equipoRepository;
    private final EntidadComercialMapper entidadComercialMapper;

    @Override
    @Transactional
    public EntidadComercialResponseDTO createEntidadComercial(EntidadComercialRequestDTO entidadComercialRequestDTO) {
        EntidadComercial entidadComercialToSave = entidadComercialMapper.toEntity(entidadComercialRequestDTO);
        EntidadComercial savedEntidadComercial = entidadComercialRepository.save(entidadComercialToSave);
        return entidadComercialMapper.toDTO(savedEntidadComercial);
    }

    @Override
    @Transactional(readOnly = true)
    public EntidadComercialResponseDTO getEntidadComercialById(Integer idEntidadComercial) {
        EntidadComercial entidadComercial = entidadComercialRepository.findById(idEntidadComercial)
                .orElseThrow(() -> new IllegalArgumentException("No existe entidad comercial con ID: " + idEntidadComercial));

        return entidadComercialMapper.toDTO(entidadComercial);
    }

    /**
     * Obtiene una página de {@code EntidadComercialResponseDTO} aplicando la paginación indicada.
     *
     * Estrategia:
     * - Primero recupera una página de identificadores mediante {@code findAllIds(pageable)} para
     *   respetar el tamaño, la página y el total de elementos sin cargar todas las entidades.
     * - Luego carga las entidades completas (con sus equipos) mediante
     *   {@code findAllWithEquiposByIds(ids)} y las mapea a DTOs.
     *
     * Esta aproximación ayuda a evitar el problema de N+1 y permite construir un {@code Page}
     * con el mismo {@code pageable} y el total obtenido de la consulta de ids.
     *
     * @param pageable criterios de paginación y ordenamiento
     * @return página de {@code EntidadComercialResponseDTO} correspondiente a la página solicitada
     */
    @Override
    @Transactional(readOnly = true)
    public Page<EntidadComercialResponseDTO> getAllEntidadesComerciales(Pageable pageable) {
        Page<Integer> idsPage = entidadComercialRepository.findAllIds(pageable);
        List<Integer> ids = idsPage.getContent();

        List<EntidadComercial> entidades = entidadComercialRepository.findAllWithEquiposByIds(ids);

        List<EntidadComercialResponseDTO> dtos = entidades.stream()
                .map(entidadComercialMapper::toDTO)
                .toList();

        return new PageImpl<>(dtos, pageable, idsPage.getTotalElements());
    }

    @Override
    @Transactional
    public EntidadComercialResponseDTO addEQuipoToEntidadComercial(Integer idEntidadComercial, Integer idEquipo) {
        EntidadComercial entidadComercial = entidadComercialRepository.findById(idEntidadComercial)
                .orElseThrow(() -> new IllegalArgumentException("No existe entidad comercial con ID: " + idEntidadComercial));

        Equipo equipo = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new IllegalArgumentException("No existe equipo con ID: " + idEquipo));

        if (equipo.getEntidadComercial() != null) {
            if (equipo.getEntidadComercial().getId().equals(entidadComercial.getId()))
                throw new IllegalArgumentException("El equipo ya pertenece a esta entidad comercial");
            else
                throw new IllegalArgumentException("El equipo ya pertenece a otra entidad comercial");
        }

        entidadComercial.getEquipos().add(equipo);
        equipo.setEntidadComercial(entidadComercial);
        equipoRepository.save(equipo);

        return entidadComercialMapper.toDTO(entidadComercial);
    }

    @Override
    @Transactional
    public void removeEquipoFromEntidadComercial(Integer idEntidadComercial, Integer idEquipo) {
        EntidadComercial entidadComercial = entidadComercialRepository.findById(idEntidadComercial)
                .orElseThrow(() -> new IllegalArgumentException("No existe entidad comercial con ID: " + idEntidadComercial));

        Equipo equipo = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new IllegalArgumentException("No existe equipo con ID: " + idEquipo));

        if (equipo.getEntidadComercial() == null || !equipo.getEntidadComercial().getId().equals(entidadComercial.getId())) {
            throw new IllegalArgumentException("El equipo no pertenece a esta entidad comercial");
        }

        entidadComercial.getEquipos().remove(equipo);
        equipo.setEntidadComercial(null);
        equipoRepository.save(equipo);
    }

    @Override
    @Transactional
    public void deleteEntidadComercialById(Integer idEntidadComercial) {
        EntidadComercial entidadComercial = entidadComercialRepository.findById(idEntidadComercial)
                .orElseThrow(() -> new IllegalArgumentException("No existe entidad comercial con ID: " + idEntidadComercial));

        if (!entidadComercial.getEquipos().isEmpty())
            throw new IllegalArgumentException("No se puede eliminar la entidad comercial porque tiene equipos asociados");

        entidadComercialRepository.deleteById(idEntidadComercial);
    }
}
