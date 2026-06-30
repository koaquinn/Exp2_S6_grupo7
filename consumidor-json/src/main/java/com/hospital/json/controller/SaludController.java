package com.hospital.json.controller;

import com.hospital.json.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/json")
public class SaludController {

    private final AppProperties appProperties;

    public SaludController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "servicio", "consumidor-json",
                "directorioSalida", appProperties.getDirectorioSalida());
    }
}
