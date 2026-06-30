package com.hospital.resumen.controller;

import com.hospital.resumen.model.ResumenMessage;
import com.hospital.resumen.service.GeneradorResumenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumen")
public class ResumenController {

    private final GeneradorResumenService generador;

    public ResumenController(GeneradorResumenService generador) {
        this.generador = generador;
    }

    @PostMapping("/generar")
    public Map<String, Object> generar() {
        List<ResumenMessage> enviados = generador.generarYPublicar();
        return Map.of(
                "publicados", enviados.size(),
                "resumenes", enviados);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "productor-resumen");
    }
}
