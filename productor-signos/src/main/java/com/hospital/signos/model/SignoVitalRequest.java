package com.hospital.signos.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SignoVitalRequest(

        @NotBlank(message = "pacienteId es obligatorio")
        String pacienteId,

        @NotBlank(message = "tipoSigno es obligatorio")
        String tipoSigno,

        @NotNull(message = "valor es obligatorio")
        Double valor,

        String unidad
) {
}
