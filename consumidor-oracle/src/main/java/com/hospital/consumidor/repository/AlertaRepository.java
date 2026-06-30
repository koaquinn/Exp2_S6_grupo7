package com.hospital.consumidor.repository;

import com.hospital.consumidor.entity.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    List<Alerta> findByPacienteId(String pacienteId);

    List<Alerta> findBySeveridad(String severidad);
}
