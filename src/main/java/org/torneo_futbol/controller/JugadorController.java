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
import org.torneo_futbol.dtos.request.JugadorRequestDTO;
import org.torneo_futbol.dtos.response.JugadorResponseDTO;
import org.torneo_futbol.model.Jugador;
import org.torneo_futbol.service.implementations.JugadorService;
import org.torneo_futbol.service.interfaces.IJugadorService;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/api/v1/jugadores")
public class JugadorController {
    private final IJugadorService jugadorService;

    @GetMapping
    public ResponseEntity<Page<JugadorResponseDTO>> getAllJugadores(Pageable pageable) {
        Page<JugadorResponseDTO> jugadores = jugadorService.getAllJugadores(pageable);
        return ResponseEntity.ok(jugadores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JugadorResponseDTO> getJugadorById(@PathVariable @Positive Integer id) {
        JugadorResponseDTO jugador = jugadorService.getJugadorById(id);
        return ResponseEntity.ok(jugador);
    }

    @PostMapping
    public ResponseEntity<JugadorResponseDTO> addJugador(@RequestBody @Valid JugadorRequestDTO jugadorRequestDTO) {
        JugadorResponseDTO jugador = jugadorService.addJugador(jugadorRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/jugadores/{id}")
                .buildAndExpand(jugador.id())
                .toUri();

        return ResponseEntity.created(location).body(jugador);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJugador(@PathVariable @Positive Integer id) {
        jugadorService.deleteJugador(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<JugadorResponseDTO> updateJugador(@PathVariable @Positive Integer id, @RequestBody @Valid JugadorRequestDTO jugadorRequestDTO) {
        JugadorResponseDTO jugadorUpdated = jugadorService.updateJugador(id, jugadorRequestDTO);
        return ResponseEntity.ok(jugadorUpdated);
    }
}
