package org.torneo_futbol.dtos.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CoachRequestDTO(
        @NotBlank
        String nombre,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 10, fraction = 2)
        BigDecimal salario,

        @NotNull
        @PastOrPresent
        LocalDate fechaContratacion
) {
}
