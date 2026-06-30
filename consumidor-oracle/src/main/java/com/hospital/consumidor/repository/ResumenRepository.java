package com.hospital.consumidor.repository;

import com.hospital.consumidor.entity.Resumen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumenRepository extends JpaRepository<Resumen, Long> {

    List<Resumen> findByPacienteId(String pacienteId);
}
