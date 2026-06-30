package com.hospital.signos.controller;

import com.hospital.signos.config.AppProperties;
import com.hospital.signos.model.AlertaMessage;
import com.hospital.signos.model.SignoVitalRequest;
import com.hospital.signos.service.EvaluadorSignosService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/signos")
public class SignosController {

    private final EvaluadorSignosService evaluador;
    private final AppProperties appProperties;

    public SignosController(EvaluadorSignosService evaluador, AppProperties appProperties) {
        this.evaluador = evaluador;
        this.appProperties = appProperties;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> recibir(@Valid @RequestBody SignoVitalRequest lectura) {
        Optional<AlertaMessage> alerta = evaluador.evaluar(lectura);
        if (alerta.isPresent()) {
            return ResponseEntity.ok(Map.of(
                    "alertaGenerada", true,
                    "alerta", alerta.get()));
        }
        return ResponseEntity.ok(Map.of(
                "alertaGenerada", false,
                "mensaje", "Signo dentro de rango normal o tipo no monitoreado"));
    }

    @GetMapping("/umbrales")
    public Map<String, AppProperties.Rango> umbrales() {
        return appProperties.getUmbrales();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "productor-signos");
    }
}
