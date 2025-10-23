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
import org.torneo_futbol.dtos.request.EntidadComercialRequestDTO;
import org.torneo_futbol.dtos.response.EntidadComercialResponseDTO;
import org.torneo_futbol.service.interfaces.IEntidadComercialService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/entidades-comerciales")
@RequiredArgsConstructor
@Validated
public class EntidadComercialController {
    private final IEntidadComercialService entidadComercialService;

    @GetMapping
    public ResponseEntity<Page<EntidadComercialResponseDTO>> getAllEntidadesComerciales(Pageable pageable) {
        Page<EntidadComercialResponseDTO> entidadesComerciales = entidadComercialService.getAllEntidadesComerciales(pageable);
        return ResponseEntity.ok(entidadesComerciales);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntidadComercialResponseDTO> getEntidadComercialById(@PathVariable @Positive Integer id) {
        EntidadComercialResponseDTO entidadComercial = entidadComercialService.getEntidadComercialById(id);
        return ResponseEntity.ok(entidadComercial);
    }

    @PostMapping
    public ResponseEntity<EntidadComercialResponseDTO> createEntidadComercial(@RequestBody @Valid EntidadComercialRequestDTO entidadComercialRequestDTO) {
        EntidadComercialResponseDTO entidadComercial = entidadComercialService.createEntidadComercial(entidadComercialRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/entidades-comerciales/{id}")
                .buildAndExpand(entidadComercial.id())
                .toUri();

        return ResponseEntity.created(location).body(entidadComercial);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEntidadComercial(@PathVariable @Positive Integer id) {
        entidadComercialService.deleteEntidadComercialById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/equipos/{idEquipo}")
    public ResponseEntity<Void> asignarEquipoAEntidadComercial(@PathVariable @Positive Integer id,
                                                               @PathVariable @Positive Integer idEquipo) {
        entidadComercialService.addEQuipoToEntidadComercial(id, idEquipo);
        // PUT de asociación: devuelve No Content sin URI
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/equipos/{idEquipo}")
    public ResponseEntity<Void> eliminarEquipoDeEntidadComercial(@PathVariable @Positive Integer id,
                                                                 @PathVariable @Positive Integer idEquipo) {
        entidadComercialService.removeEquipoFromEntidadComercial(id, idEquipo);
        return ResponseEntity.noContent().build();
    }
}
