package com.hospital.json.listener;

import com.hospital.json.model.AlertaMessage;
import com.hospital.json.service.GeneradorJsonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AlertaJsonListener {

    private static final Logger log = LoggerFactory.getLogger(AlertaJsonListener.class);

    private final GeneradorJsonService generador;

    public AlertaJsonListener(GeneradorJsonService generador) {
        this.generador = generador;
    }

    @RabbitListener(queues = "alertas.json.q")
    public void recibir(AlertaMessage alerta) {
        try {
            generador.guardar(alerta);
        } catch (IOException e) {
            log.error("Error generando archivo .json para paciente {}: {}",
                    alerta.pacienteId(), e.getMessage());
            throw new RuntimeException("No se pudo generar el archivo .json", e);
        }
    }
}
