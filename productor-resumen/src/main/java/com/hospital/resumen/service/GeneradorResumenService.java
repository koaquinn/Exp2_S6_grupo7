package com.hospital.resumen.service;

import com.hospital.resumen.config.AppProperties;
import com.hospital.resumen.model.ResumenMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class GeneradorResumenService {

    private static final Logger log = LoggerFactory.getLogger(GeneradorResumenService.class);

    private static final Map<String, double[]> BASE = Map.of(
            "FRECUENCIA_CARDIACA", new double[]{70, 12},
            "SPO2", new double[]{97, 2},
            "TEMPERATURA", new double[]{36.6, 0.4},
            "PRESION_SISTOLICA", new double[]{120, 15},
            "FRECUENCIA_RESPIRATORIA", new double[]{16, 3});

    private final AppProperties appProperties;
    private final RabbitTemplate rabbitTemplate;

    public GeneradorResumenService(AppProperties appProperties, RabbitTemplate rabbitTemplate) {
        this.appProperties = appProperties;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedRateString = "${app.intervalo-ms:300000}", initialDelayString = "${app.delay-inicial-ms:15000}")
    public void publicarResumenesProgramados() {
        log.info("Ejecutando generacion programada de resumenes...");
        List<ResumenMessage> enviados = generarYPublicar();
        log.info("Resumenes publicados: {}", enviados.size());
    }

    public List<ResumenMessage> generarYPublicar() {
        List<ResumenMessage> resultados = new ArrayList<>();
        OffsetDateTime fin = OffsetDateTime.now();
        OffsetDateTime inicio = fin.minusMinutes(5);

        for (String paciente : appProperties.getPacientes()) {
            for (String tipo : appProperties.getTiposSigno()) {
                ResumenMessage resumen = construirResumen(paciente, tipo.toUpperCase(Locale.ROOT), inicio, fin);
                String routingKey = "resumen." + tipo.toLowerCase(Locale.ROOT);
                rabbitTemplate.convertAndSend(appProperties.getExchange(), routingKey, resumen);
                log.info("Resumen publicado [{}] paciente={} prom={}", routingKey, paciente, resumen.valorPromedio());
                resultados.add(resumen);
            }
        }
        return resultados;
    }

    private ResumenMessage construirResumen(String paciente, String tipo,
                                            OffsetDateTime inicio, OffsetDateTime fin) {
        double[] base = BASE.getOrDefault(tipo, new double[]{50, 10});
        Random rnd = ThreadLocalRandom.current();
        int muestras = 8 + rnd.nextInt(8);

        double suma = 0, min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (int i = 0; i < muestras; i++) {
            double v = base[0] + rnd.nextGaussian() * base[1];
            v = Math.round(v * 100.0) / 100.0;
            suma += v;
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        double promedio = Math.round((suma / muestras) * 100.0) / 100.0;

        return new ResumenMessage(paciente, tipo, promedio, min, max, muestras, inicio, fin, OffsetDateTime.now());
    }
}
