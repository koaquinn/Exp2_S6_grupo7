package com.hospital.signos.service;

import com.hospital.signos.config.AppProperties;
import com.hospital.signos.model.AlertaMessage;
import com.hospital.signos.model.SignoVitalRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
public class EvaluadorSignosService {

    private static final Logger log = LoggerFactory.getLogger(EvaluadorSignosService.class);

    private final AppProperties appProperties;
    private final RabbitTemplate rabbitTemplate;

    public EvaluadorSignosService(AppProperties appProperties, RabbitTemplate rabbitTemplate) {
        this.appProperties = appProperties;
        this.rabbitTemplate = rabbitTemplate;
    }

    public Optional<AlertaMessage> evaluar(SignoVitalRequest lectura) {
        String tipo = lectura.tipoSigno().trim().toUpperCase(Locale.ROOT);
        AppProperties.Rango rango = appProperties.getUmbrales().get(tipo);

        if (rango == null) {
            log.warn("Tipo de signo sin umbral configurado: {}. No se evalua.", tipo);
            return Optional.empty();
        }

        double valor = lectura.valor();
        boolean fueraDeRango = valor < rango.getMin() || valor > rango.getMax();
        if (!fueraDeRango) {
            log.info("Signo normal: paciente={} tipo={} valor={} (rango {}-{})",
                    lectura.pacienteId(), tipo, valor, rango.getMin(), rango.getMax());
            return Optional.empty();
        }

        String severidad = calcularSeveridad(valor, rango);
        String unidad = lectura.unidad() != null && !lectura.unidad().isBlank()
                ? lectura.unidad() : rango.getUnidad();
        String mensaje = construirMensaje(tipo, valor, unidad, rango);

        AlertaMessage alerta = new AlertaMessage(
                lectura.pacienteId(), tipo, valor, unidad,
                rango.getMin(), rango.getMax(), severidad, mensaje, OffsetDateTime.now());

        String routingKey = "alerta." + tipo.toLowerCase(Locale.ROOT);
        rabbitTemplate.convertAndSend(appProperties.getExchange(), routingKey, alerta);
        log.warn("ALERTA publicada [{}] paciente={} {}={}{} severidad={}",
                routingKey, alerta.pacienteId(), tipo, valor, unidad, severidad);

        return Optional.of(alerta);
    }

    private String calcularSeveridad(double valor, AppProperties.Rango rango) {
        double exceso = valor > rango.getMax() ? valor - rango.getMax() : rango.getMin() - valor;
        double ancho = Math.max(rango.getMax() - rango.getMin(), 0.0001);
        double ratio = exceso / ancho;
        if (ratio >= 0.30) {
            return "CRITICA";
        } else if (ratio >= 0.10) {
            return "ALTA";
        }
        return "MEDIA";
    }

    private String construirMensaje(String tipo, double valor, String unidad, AppProperties.Rango rango) {
        String direccion = valor > rango.getMax() ? "por encima" : "por debajo";
        return String.format(Locale.ROOT,
                "%s = %.2f %s, %s del rango normal (%.2f - %.2f)",
                tipo, valor, unidad, direccion, rango.getMin(), rango.getMax());
    }
}
