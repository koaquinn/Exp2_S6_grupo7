package com.hospital.json.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.json.config.AppProperties;
import com.hospital.json.model.AlertaMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GeneradorJsonService {

    private static final Logger log = LoggerFactory.getLogger(GeneradorJsonService.class);
    private static final DateTimeFormatter SELLO =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT);

    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final AtomicLong contador = new AtomicLong();

    public GeneradorJsonService(ObjectMapper objectMapper, AppProperties appProperties) {
        this.objectMapper = objectMapper;
        this.appProperties = appProperties;
    }

    public Path guardar(AlertaMessage alerta) throws IOException {
        Path directorio = Paths.get(appProperties.getDirectorioSalida());
        Files.createDirectories(directorio);

        String sello = OffsetDateTime.now(ZoneOffset.UTC).format(SELLO);
        String secuencia = String.format(Locale.ROOT, "%05d", contador.incrementAndGet());
        String paciente = alerta.pacienteId() != null ? alerta.pacienteId() : "SIN_ID";
        String nombre = String.format("alerta-%s-%s-%s.json", paciente, sello, secuencia);

        Path archivo = directorio.resolve(nombre);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(archivo.toFile(), alerta);

        log.info("Archivo .json generado: {}", archivo.toAbsolutePath());
        return archivo;
    }
}
