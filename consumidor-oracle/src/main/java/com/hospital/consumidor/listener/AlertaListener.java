package com.hospital.consumidor.listener;

import com.hospital.consumidor.entity.Alerta;
import com.hospital.consumidor.model.AlertaMessage;
import com.hospital.consumidor.repository.AlertaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class AlertaListener {

    private static final Logger log = LoggerFactory.getLogger(AlertaListener.class);

    private final AlertaRepository repository;

    public AlertaListener(AlertaRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "alertas.oracle.q")
    public void recibir(AlertaMessage msg) {
        Alerta alerta = new Alerta();
        alerta.setPacienteId(msg.pacienteId());
        alerta.setTipoSigno(msg.tipoSigno());
        alerta.setValor(msg.valor());
        alerta.setUnidad(msg.unidad());
        alerta.setUmbralMin(msg.umbralMin());
        alerta.setUmbralMax(msg.umbralMax());
        alerta.setSeveridad(msg.severidad());
        alerta.setMensaje(msg.mensaje());
        alerta.setFechaHora(aLocalDateTime(msg.fechaHora() != null
                ? msg.fechaHora().toLocalDateTime() : null));

        Alerta guardada = repository.save(alerta);
        log.info("Alerta persistida en Oracle: id={} paciente={} tipo={} severidad={}",
                guardada.getId(), guardada.getPacienteId(), guardada.getTipoSigno(), guardada.getSeveridad());
    }

    private LocalDateTime aLocalDateTime(LocalDateTime valor) {
        return valor != null ? valor : LocalDateTime.now(ZoneOffset.UTC);
    }
}
