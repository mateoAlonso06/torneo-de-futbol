package org.torneo_futbol.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.torneo_futbol.dtos.request.EquipoRequestDTO;
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;
import org.torneo_futbol.service.interfaces.IEquipoService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/equipos")
@RequiredArgsConstructor
@Validated
public class EquipoController {
    private final IEquipoService equipoService;

    @GetMapping
    public ResponseEntity<Page<EquipoResponseDTO>> getAllEquipos(Pageable pageable) {
        Page<EquipoResponseDTO> equiposPage = equipoService.getEquipos(pageable);
        return ResponseEntity.ok(equiposPage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> getEquipoById(@PathVariable @Positive Integer id) {
        EquipoResponseDTO equipo = equipoService.getEquipoById(id);
        return ResponseEntity.ok(equipo);
    }

    @GetMapping("/{id}/jugadores")
    public ResponseEntity<Page<JugadorResponseDTO>> getJugadoresFromEquipo(@PathVariable @Positive Integer id, Pageable pageable)  {
        Page<JugadorResponseDTO> jugadoresPage = equipoService.getJugadoresByEquipoId(id, pageable);
        return ResponseEntity.ok(jugadoresPage);
    }

    @PostMapping
    public ResponseEntity<EquipoResponseDTO> createEquipo(@RequestBody @Valid EquipoRequestDTO equipoRequestDTO) {
        EquipoResponseDTO equipo = equipoService.createEquipo(equipoRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/equipos/{id}")
                .buildAndExpand(equipo.id())
                .toUri();

        return ResponseEntity.created(location).body(equipo);
    }

    @GetMapping("/nombre/{name}")
    public ResponseEntity<EquipoResponseDTO> getEquipoByName(@PathVariable String name) {
        EquipoResponseDTO equipo = equipoService.getEquipoByName(name);
        return ResponseEntity.ok(equipo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipo(@PathVariable @Positive Integer id) {
        equipoService.deleteEquipo(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipoResponseDTO> updateEquipo(@PathVariable @Positive Integer id,
                                                          @RequestBody @Valid EquipoRequestDTO equipoRequestDTO) {
        EquipoResponseDTO equipo = equipoService.updateEquipo(id, equipoRequestDTO);
        // PUT individual: devuelve el contenido actualizado
        return ResponseEntity.ok(equipo);
    }

    // POST de asociación: agregar jugador a equipo (crea nueva relación)
    @PostMapping("/{equipoId}/jugadores/{jugadorId}")
    public ResponseEntity<EquipoResponseDTO> addJugadorToEquipo(@PathVariable @Positive Integer equipoId,
                                                   @PathVariable @Positive Integer jugadorId) {
        EquipoResponseDTO equipoResponse = equipoService.addJugadorToEquipo(equipoId, jugadorId);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/equipos/{equipoId}/jugadores/{jugadorId}")
                .buildAndExpand(equipoId, jugadorId)
                .toUri();

        return ResponseEntity.created(location).body(equipoResponse);
    }

    @DeleteMapping("/{equipoId}/jugadores/{jugadorId}")
    public ResponseEntity<Void> removeJugadorFromEquipo(@PathVariable @Positive Integer equipoId,
                                                        @PathVariable @Positive Integer jugadorId) {
        equipoService.deleteJugadorFromEquipo(equipoId, jugadorId);
        return ResponseEntity.noContent().build();
    }
}
