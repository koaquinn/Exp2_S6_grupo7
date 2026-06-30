package com.hospital.consumidor.model;

import java.time.OffsetDateTime;

public record ResumenMessage(
        String pacienteId,
        String tipoSigno,
        Double valorPromedio,
        Double valorMinimo,
        Double valorMaximo,
        Integer muestras,
        OffsetDateTime periodoInicio,
        OffsetDateTime periodoFin,
        OffsetDateTime fechaHora
) {
}
