package com.hospital.consumidor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ALERTAS")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "PACIENTE_ID", nullable = false)
    private String pacienteId;

    @Column(name = "TIPO_SIGNO", nullable = false)
    private String tipoSigno;

    @Column(name = "VALOR", nullable = false)
    private Double valor;

    @Column(name = "UNIDAD")
    private String unidad;

    @Column(name = "UMBRAL_MIN")
    private Double umbralMin;

    @Column(name = "UMBRAL_MAX")
    private Double umbralMax;

    @Column(name = "SEVERIDAD")
    private String severidad;

    @Column(name = "MENSAJE")
    private String mensaje;

    @Column(name = "FECHA_HORA", nullable = false)
    private LocalDateTime fechaHora;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(String pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getTipoSigno() {
        return tipoSigno;
    }

    public void setTipoSigno(String tipoSigno) {
        this.tipoSigno = tipoSigno;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public Double getUmbralMin() {
        return umbralMin;
    }

    public void setUmbralMin(Double umbralMin) {
        this.umbralMin = umbralMin;
    }

    public Double getUmbralMax() {
        return umbralMax;
    }

    public void setUmbralMax(Double umbralMax) {
        this.umbralMax = umbralMax;
    }

    public String getSeveridad() {
        return severidad;
    }

    public void setSeveridad(String severidad) {
        this.severidad = severidad;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
}
