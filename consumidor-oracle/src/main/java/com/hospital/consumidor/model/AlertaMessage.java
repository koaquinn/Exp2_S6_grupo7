package com.hospital.consumidor.model;

import java.time.OffsetDateTime;

public record AlertaMessage(
        String pacienteId,
        String tipoSigno,
        Double valor,
        String unidad,
        Double umbralMin,
        Double umbralMax,
        String severidad,
        String mensaje,
        OffsetDateTime fechaHora
) {
}
