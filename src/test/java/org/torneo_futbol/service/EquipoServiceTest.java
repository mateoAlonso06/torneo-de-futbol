package org.torneo_futbol.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.torneo_futbol.dtos.request.EquipoRequestDTO;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;
import org.torneo_futbol.mapper.EquipoMapper;
import org.torneo_futbol.mapper.JugadorMapper;
import org.torneo_futbol.model.Equipo;
import org.torneo_futbol.model.Jugador;
import org.torneo_futbol.repository.IEquipoRepository;
import org.torneo_futbol.repository.IJugadorRepository;
import org.torneo_futbol.service.implementations.EquipoService;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class EquipoServiceTest {
    @InjectMocks
    private EquipoService equipoService;

    @Mock
    private IEquipoRepository equipoRepository;

    @Mock
    private IJugadorRepository jugadorRepository;

    @Mock
    private EquipoMapper equipoMapper;

    @Mock
    private JugadorMapper jugadorMapper;

    @Test
    public void getEquipos_returnsPagedEquipoResponseDTO() {
        Pageable pageable = PageRequest.of(0, 10);

        List<Equipo> equipos = List.of(
                Equipo.builder()
                        .id(1)
                        .nombre("River")
                        .build(),
                Equipo.builder()
                        .id(2)
                        .nombre("Boca")
                        .build()
        );

        EquipoResponseDTO dto1 = new EquipoResponseDTO(1, "River", null, null, null, null);
        EquipoResponseDTO dto2 = new EquipoResponseDTO(2, "Boca", null, null, null, null);

        PageImpl<Equipo> page = new PageImpl<>(equipos, pageable, 2);

        Mockito.when(equipoRepository.findAll(pageable)).thenReturn(page);
        Mockito.when(equipoMapper.toDTO(Mockito.any())).thenReturn(dto1, dto2);

        Page<EquipoResponseDTO> resultado = equipoService.getEquipos(pageable);

        assertNotNull(resultado);
        assertEquals(2, resultado.getTotalElements());
        assertEquals(1, resultado.getTotalPages());
        assertEquals("River", resultado.getContent().get(0).nombre());
        assertEquals("Boca", resultado.getContent().get(1).nombre());

        Mockito.verify(equipoRepository, Mockito.times(1)).findAll(pageable);
    }

    @Test
    public void getJugadoresByEquipoId_returnsJugadoresDTO() {
        Pageable pageable = PageRequest.of(0, 10);

        Equipo equipo = new Equipo(1, "Racing", null, null, null, null);
        List<Jugador> jugadores = List.of(
                new Jugador(1, "Mateo", "delantero", equipo),
                new Jugador(2, "Ramon", "delantero", equipo),
                new Jugador(3, "Aaron", "arquiero", equipo)
        );

        PageImpl<Jugador> page = new PageImpl(jugadores, pageable, 3);

        JugadorResponseDTO dto1 = new JugadorResponseDTO(1, "Mateo", "delantero", 1);
        JugadorResponseDTO dto2 = new JugadorResponseDTO(2, "Ramon", "delantero", 1);
        JugadorResponseDTO dto3 = new JugadorResponseDTO(3, "Aaron", "arquiero", 1);

        Mockito.when(equipoRepository.findById(1)).thenReturn(Optional.of(equipo));
        Mockito.when(equipoRepository.findJugadoresByEquipo(1, pageable)).thenReturn(page);

        Mockito.when(jugadorMapper.toDTO(Mockito.argThat(j -> j != null && j.getNombre().equals("Mateo")))).thenReturn(dto1);
        Mockito.when(jugadorMapper.toDTO(Mockito.argThat(j -> j != null && j.getNombre().equals("Ramon")))).thenReturn(dto2);
        Mockito.when(jugadorMapper.toDTO(Mockito.argThat(j -> j != null && j.getNombre().equals("Aaron")))).thenReturn(dto3);

        Page<JugadorResponseDTO> resultado = equipoService.getJugadoresByEquipoId(1, pageable);

        assertNotNull(resultado);
        assertEquals(3, resultado.getTotalElements());
        assertEquals(1, resultado.getTotalPages());
        assertEquals("Mateo", resultado.getContent().get(0).nombre());
        assertEquals("Ramon", resultado.getContent().get(1).nombre());
        assertEquals("Aaron", resultado.getContent().get(2).nombre());
        Mockito.verify(equipoRepository, Mockito.times(1)).findById(1);
        Mockito.verify(equipoRepository, Mockito.times(1)).findJugadoresByEquipo(1, pageable);
        Mockito.verify(jugadorMapper, Mockito.times(1)).toDTO(Mockito.argThat(j -> j.getNombre().equals("Mateo")));
        Mockito.verify(jugadorMapper, Mockito.times(1)).toDTO(Mockito.argThat(j -> j.getNombre().equals("Ramon")));
        Mockito.verify(jugadorMapper, Mockito.times(1)).toDTO(Mockito.argThat(j -> j.getNombre().equals("Aaron")));
    }

    @Test
    public void getJugadoresByEquipoId_whenEquipoNotFound_thenThrowsException() {
        Pageable pageable = PageRequest.of(0, 10);
        Integer id = 1;

        Mockito.when(equipoRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> equipoService.getJugadoresByEquipoId(id, pageable));
        Mockito.verify(equipoRepository, Mockito.times(1)).findById(id);
    }


    @Test
    public void getEquipoById_WhenEquipoExists_thenReturnEquipo() {
        Integer id = 1;
        Equipo equipo = new Equipo(1, "Racing", null, null, null, null);

        Mockito.when(equipoRepository.findByIdWithAllRelations(id)).thenReturn(Optional.of(equipo));
        Mockito.when(equipoMapper.toDTO(Mockito.any())).thenReturn(new EquipoResponseDTO(1, "Racing", null, null, null, null));

        EquipoResponseDTO resultado = equipoService.getEquipoById(id);

        assertNotNull(resultado);
        assertEquals(equipo.getNombre(), resultado.nombre());
        assertEquals(equipo.getId(), resultado.id());
        Mockito.verify(equipoRepository, Mockito.times(1)).findByIdWithAllRelations(id);
        Mockito.verify(equipoMapper, Mockito.times(1)).toDTO(Mockito.any());
    }

    @Test
    public void getEquipoById_WhenEquipoNotFound_thenThrowsException() {
        Integer id = 1;
        Mockito.when(equipoRepository.findByIdWithAllRelations(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> equipoService.getEquipoById(id));
        Mockito.verify(equipoRepository, Mockito.times(1)).findByIdWithAllRelations(id);
    }

    @Test
    public void getEquipoByName_whenEquipoExists_thenReturnsEquipo() {
        String name = "Racing";
        Equipo equipo = new Equipo(1, name, null, null, null, null);

        Mockito.when(equipoRepository.findByNombre(name)).thenReturn(Optional.of(equipo));
        Mockito.when(equipoMapper.toDTO(Mockito.any())).thenReturn(new EquipoResponseDTO(1, "Racing", null, null, null, null));

        EquipoResponseDTO resultado = equipoService.getEquipoByName(name);

        assertNotNull(resultado);
        assertEquals(equipo.getNombre(), resultado.nombre());
        assertEquals(equipo.getId(), resultado.id());
        Mockito.verify(equipoRepository, Mockito.times(1)).findByNombre(name);
        Mockito.verify(equipoMapper, Mockito.times(1)).toDTO(Mockito.any());
    }

    @Test
    public void getEquipoByName_whenEquipoNotFound_thenThrowsException() {
        String name = "Racing";
        Mockito.when(equipoRepository.findByNombre(name)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> equipoService.getEquipoByName(name));
        Mockito.verify(equipoRepository, Mockito.times(1)).findByNombre(name);
    }

    @Test
    public void createEquipo_savesAndReturnsEquipo() {
        Equipo equipo = new Equipo(null, "Racing", null, null, null, null);
        // deberia recibir un equipo request dto -> utilizo any() para simplificar
        Mockito.when(equipoMapper.toEntity(Mockito.any())).thenReturn(equipo);
        Mockito.when(equipoRepository.save(Mockito.any())).thenReturn(equipo);
        Mockito.when(equipoMapper.toDTO(Mockito.any())).thenReturn(new EquipoResponseDTO(null, "Racing", null, null, null, null));

        EquipoResponseDTO resultado = equipoService.createEquipo(Mockito.any());

        assertNotNull(resultado);
        assertEquals(equipo.getNombre(), resultado.nombre());
        Mockito.verify(equipoMapper, Mockito.times(1)).toEntity(Mockito.any());
        Mockito.verify(equipoRepository, Mockito.times(1)).save(Mockito.any());
        Mockito.verify(equipoMapper, Mockito.times(1)).toDTO(Mockito.any());
    }

    @Test
    public void createEquipo_whenMapperFails_thenThrowsException() {
        EquipoRequestDTO requestDTO = new EquipoRequestDTO("Racing");
        // Simula que el mapeo a entidad no funciona y deja campos que son obligatorios en null
        Mockito.when(equipoMapper.toEntity(requestDTO)).thenReturn(new Equipo());
        Mockito.when(equipoRepository.save(Mockito.any())).thenThrow(new DataIntegrityViolationException("Campo obligatorio nulo"));

        assertThrows(DataIntegrityViolationException.class, () -> equipoService.createEquipo(requestDTO));
        Mockito.verify(equipoMapper, Mockito.times(1)).toEntity(requestDTO);
        Mockito.verify(equipoRepository, Mockito.times(1)).save(Mockito.any());
    }

    @Test
    public void updateEquipo_whenUpdatesHaveExit_thenReturnUpdatedTeam() {
        Integer id = 1;
        EquipoRequestDTO requestDTO = new EquipoRequestDTO("Racing S.A");

        Equipo equipoSaved = new Equipo(id, "Racing", null, null, null, null);
        Equipo updatedEquipo = new Equipo(1, "Racing S.A", null, null, null, null);

        Mockito.when(equipoRepository.findByIdWithAllRelations(id)).thenReturn(Optional.of(equipoSaved));
        Mockito.when(equipoRepository.save(updatedEquipo)).thenReturn(updatedEquipo);
        Mockito.when(equipoMapper.toDTO(Mockito.any())).thenReturn(new EquipoResponseDTO(1, "Racing S.A", null, null, null, null));

        EquipoResponseDTO resultado = equipoService.updateEquipo(id, requestDTO);

        assertNotNull(resultado);
        assertEquals(updatedEquipo.getNombre(), resultado.nombre());
        Mockito.verify(equipoRepository, Mockito.times(1)).findByIdWithAllRelations(id);
        Mockito.verify(equipoRepository, Mockito.times(1)).save(updatedEquipo);
        Mockito.verify(equipoMapper, Mockito.times(1)).toDTO(Mockito.any());
    }

    @Test
    public void updateEquipo_whenEquipoNotFound_thenThrowsException() {
        Integer id = 1;
        EquipoRequestDTO requestDTO = new EquipoRequestDTO("Racing S.A");

        Mockito.when(equipoRepository.findByIdWithAllRelations(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> equipoService.updateEquipo(id, requestDTO));
        Mockito.verify(equipoRepository, Mockito.times(1)).findByIdWithAllRelations(id);
    }

    @Test
    public void deleteEquipo_whenEquipoHasNoRelations_thenDeletesEquipo() {
        Integer id = 1;
        Equipo  equipoSaved = new Equipo(id, "Racing", null, null, null, null);

        Mockito.when(equipoRepository.findByIdWithAllRelations(id)).thenReturn(Optional.of(equipoSaved));
        equipoService.deleteEquipo(id);

        Mockito.verify(equipoRepository, Mockito.times(1)).findByIdWithAllRelations(id);
    }
}
