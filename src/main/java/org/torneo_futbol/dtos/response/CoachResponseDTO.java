package org.torneo_futbol.dtos.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CoachResponseDTO(
        Integer id,
        String nombre,
        BigDecimal salario,
        LocalDate fechaContratacion,
        Integer equipoId,
        String equipoNombre
) {
}
