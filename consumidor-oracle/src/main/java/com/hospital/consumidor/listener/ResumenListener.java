package com.hospital.consumidor.listener;

import com.hospital.consumidor.entity.Resumen;
import com.hospital.consumidor.model.ResumenMessage;
import com.hospital.consumidor.repository.ResumenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class ResumenListener {

    private static final Logger log = LoggerFactory.getLogger(ResumenListener.class);

    private final ResumenRepository repository;

    public ResumenListener(ResumenRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "resumenes.q")
    public void recibir(ResumenMessage msg) {
        Resumen resumen = new Resumen();
        resumen.setPacienteId(msg.pacienteId());
        resumen.setTipoSigno(msg.tipoSigno());
        resumen.setValorPromedio(msg.valorPromedio());
        resumen.setValorMinimo(msg.valorMinimo());
        resumen.setValorMaximo(msg.valorMaximo());
        resumen.setMuestras(msg.muestras());
        resumen.setPeriodoInicio(aLocal(msg.periodoInicio()));
        resumen.setPeriodoFin(aLocal(msg.periodoFin()));
        resumen.setFechaHora(msg.fechaHora() != null
                ? msg.fechaHora().toLocalDateTime() : LocalDateTime.now(ZoneOffset.UTC));

        Resumen guardado = repository.save(resumen);
        log.info("Resumen persistido en Oracle: id={} paciente={} tipo={} promedio={}",
                guardado.getId(), guardado.getPacienteId(), guardado.getTipoSigno(), guardado.getValorPromedio());
    }

    private LocalDateTime aLocal(OffsetDateTime valor) {
        return valor != null ? valor.toLocalDateTime() : null;
    }
}
