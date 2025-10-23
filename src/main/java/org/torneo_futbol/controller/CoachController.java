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
import org.torneo_futbol.dtos.request.CoachRequestDTO;
import org.torneo_futbol.dtos.response.CoachResponseDTO;
import org.torneo_futbol.service.interfaces.IDirectorTecnicoService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/directores-tecnicos")
@RequiredArgsConstructor
@Validated
public class CoachController {
    private final IDirectorTecnicoService directorTecnicoService;

    @GetMapping
    public ResponseEntity<Page<CoachResponseDTO>> getAll(Pageable pageable) {
        Page<CoachResponseDTO> coaches = directorTecnicoService.getCoaches(pageable);
        return ResponseEntity.ok(coaches);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CoachResponseDTO> getById(@PathVariable @Positive Integer id) {
        CoachResponseDTO coach = directorTecnicoService.getCoachById(id);
        return ResponseEntity.ok(coach);
    }

    @PostMapping
    public ResponseEntity<CoachResponseDTO> saveCoach(@RequestBody @Valid CoachRequestDTO coachRequestDTO) {
        CoachResponseDTO savedCoach = directorTecnicoService.createCoach(coachRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/directores-tecnicos/{id}")
                .buildAndExpand(savedCoach.id())
                .toUri();

        return ResponseEntity.created(location).body(savedCoach);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CoachResponseDTO> updateCoach(@PathVariable @Positive Integer id,
                                                        @RequestBody @Valid CoachRequestDTO coachDTO) {
        CoachResponseDTO coachToUpdate = directorTecnicoService.updateCoach(id, coachDTO);
        // PUT individual: devuelve el contenido actualizado
        return ResponseEntity.ok(coachToUpdate);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoach(@PathVariable @Positive Integer id) {
        directorTecnicoService.deleteCoach(id);
        return ResponseEntity.noContent().build();
    }
}
