package com.hospital.consumidor.controller;

import com.hospital.consumidor.entity.Resumen;
import com.hospital.consumidor.repository.ResumenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumenes")
public class ResumenController {

    private final ResumenRepository repository;

    public ResumenController(ResumenRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Resumen> listar(@RequestParam(required = false) String pacienteId) {
        if (pacienteId != null) {
            return repository.findByPacienteId(pacienteId);
        }
        return repository.findAll();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servicio", "consumidor-oracle");
    }
}
