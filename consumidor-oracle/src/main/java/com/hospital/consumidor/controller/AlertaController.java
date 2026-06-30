package com.hospital.consumidor.controller;

import com.hospital.consumidor.entity.Alerta;
import com.hospital.consumidor.repository.AlertaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaRepository repository;

    public AlertaController(AlertaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Alerta> listar(@RequestParam(required = false) String pacienteId,
                               @RequestParam(required = false) String severidad) {
        if (pacienteId != null) {
            return repository.findByPacienteId(pacienteId);
        }
        if (severidad != null) {
            return repository.findBySeveridad(severidad);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Alerta> obtener(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Alerta> crear(@Valid @RequestBody Alerta alerta) {
        alerta.setId(null);
        if (alerta.getFechaHora() == null) {
            alerta.setFechaHora(LocalDateTime.now(ZoneOffset.UTC));
        }
        Alerta guardada = repository.save(alerta);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Alerta> actualizar(@PathVariable Long id, @RequestBody Alerta cambios) {
        return repository.findById(id).map(alerta -> {
            alerta.setPacienteId(cambios.getPacienteId());
            alerta.setTipoSigno(cambios.getTipoSigno());
            alerta.setValor(cambios.getValor());
            alerta.setUnidad(cambios.getUnidad());
            alerta.setUmbralMin(cambios.getUmbralMin());
            alerta.setUmbralMax(cambios.getUmbralMax());
            alerta.setSeveridad(cambios.getSeveridad());
            alerta.setMensaje(cambios.getMensaje());
            if (cambios.getFechaHora() != null) {
                alerta.setFechaHora(cambios.getFechaHora());
            }
            return ResponseEntity.ok(repository.save(alerta));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
