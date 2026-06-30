package com.hospital.resumen.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String exchange = "hospital.signos";

    private List<String> pacientes = List.of("PAC-001", "PAC-002");

    private List<String> tiposSigno = List.of("FRECUENCIA_CARDIACA", "SPO2", "TEMPERATURA");

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public List<String> getPacientes() {
        return pacientes;
    }

    public void setPacientes(List<String> pacientes) {
        this.pacientes = pacientes;
    }

    public List<String> getTiposSigno() {
        return tiposSigno;
    }

    public void setTiposSigno(List<String> tiposSigno) {
        this.tiposSigno = tiposSigno;
    }
}
