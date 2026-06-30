package com.hospital.resumen.model;

import java.time.OffsetDateTime;

public record ResumenMessage(
        String pacienteId,
        String tipoSigno,
        double valorPromedio,
        double valorMinimo,
        double valorMaximo,
        int muestras,
        OffsetDateTime periodoInicio,
        OffsetDateTime periodoFin,
        OffsetDateTime fechaHora
) {
}
