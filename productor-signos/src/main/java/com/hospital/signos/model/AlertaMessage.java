package com.hospital.signos.model;

import java.time.OffsetDateTime;

public record AlertaMessage(
        String pacienteId,
        String tipoSigno,
        double valor,
        String unidad,
        double umbralMin,
        double umbralMax,
        String severidad,
        String mensaje,
        OffsetDateTime fechaHora
) {
}
