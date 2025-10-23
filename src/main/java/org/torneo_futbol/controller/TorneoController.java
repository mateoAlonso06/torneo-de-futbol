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
import org.torneo_futbol.dtos.response.EquipoResponseDTO;
import org.torneo_futbol.dtos.request.TorneoRequestDTO;
import org.torneo_futbol.dtos.response.TorneoResponseDTO;
import org.torneo_futbol.service.interfaces.ITorneoService;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/torneos")
@Validated
public class TorneoController {
    private final ITorneoService torneoService;

    @GetMapping("/{id}/equipos")
    public ResponseEntity<Page<EquipoResponseDTO>> getEquiposFromTorneo(@PathVariable @Positive Integer id, Pageable pageable) {
        Page<EquipoResponseDTO> equipos = torneoService.getEquiposFromTorneo(id, pageable);
        return ResponseEntity.ok(equipos);
    }

    @GetMapping
    public ResponseEntity<Page<TorneoResponseDTO>> getAllTorneos(Pageable pageable) {
        Page<TorneoResponseDTO> torneos = torneoService.getAllTorneos(pageable);
        return ResponseEntity.ok(torneos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TorneoResponseDTO> getTorneoById(@PathVariable @Positive Integer id) {
        TorneoResponseDTO torneo = torneoService.getTorneoById(id);
        return ResponseEntity.ok(torneo);
    }

    @PostMapping
    public ResponseEntity<TorneoResponseDTO> createTorneo(@RequestBody @Valid TorneoRequestDTO torneoRequestDTO) {
        TorneoResponseDTO createdTorneo = torneoService.createTorneo(torneoRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/torneos/{id}")
                .buildAndExpand(createdTorneo.id())
                .toUri();

        return ResponseEntity.created(location).body(createdTorneo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTorneo(@PathVariable @Positive Integer id) {
        torneoService.deleteTorneo(id);
        return ResponseEntity.noContent().build();
    }

    // POST de asociación: agregar equipo a torneo (crea nueva relación)
    @PostMapping("/{idTorneo}/equipos/{idEquipo}")
    public ResponseEntity<TorneoResponseDTO> addEquipoToTorneo(@PathVariable @Positive Integer idTorneo,
                                                  @PathVariable @Positive Integer idEquipo) {
        TorneoResponseDTO torneoResponse = torneoService.addEquipoToTorneo(idTorneo, idEquipo);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/torneos/{idTorneo}/equipos/{idEquipo}")
                .buildAndExpand(idTorneo, idEquipo)
                .toUri();

        return ResponseEntity.created(location).body(torneoResponse);
    }

    @DeleteMapping("/{idTorneo}/equipos/{idEquipo}")
    public ResponseEntity<Void> removeEquipoFromTorneo(@PathVariable @Positive Integer idTorneo,
                                                       @PathVariable @Positive Integer idEquipo) {
        torneoService.removeEquipoFromTorneo(idTorneo, idEquipo);
        return ResponseEntity.noContent().build();
    }
}
