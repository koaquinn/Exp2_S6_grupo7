package com.hospital.consumidor.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "RESUMENES")
public class Resumen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "PACIENTE_ID", nullable = false)
    private String pacienteId;

    @Column(name = "TIPO_SIGNO", nullable = false)
    private String tipoSigno;

    @Column(name = "VALOR_PROMEDIO")
    private Double valorPromedio;

    @Column(name = "VALOR_MINIMO")
    private Double valorMinimo;

    @Column(name = "VALOR_MAXIMO")
    private Double valorMaximo;

    @Column(name = "MUESTRAS")
    private Integer muestras;

    @Column(name = "PERIODO_INICIO")
    private LocalDateTime periodoInicio;

    @Column(name = "PERIODO_FIN")
    private LocalDateTime periodoFin;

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

    public Double getValorPromedio() {
        return valorPromedio;
    }

    public void setValorPromedio(Double valorPromedio) {
        this.valorPromedio = valorPromedio;
    }

    public Double getValorMinimo() {
        return valorMinimo;
    }

    public void setValorMinimo(Double valorMinimo) {
        this.valorMinimo = valorMinimo;
    }

    public Double getValorMaximo() {
        return valorMaximo;
    }

    public void setValorMaximo(Double valorMaximo) {
        this.valorMaximo = valorMaximo;
    }

    public Integer getMuestras() {
        return muestras;
    }

    public void setMuestras(Integer muestras) {
        this.muestras = muestras;
    }

    public LocalDateTime getPeriodoInicio() {
        return periodoInicio;
    }

    public void setPeriodoInicio(LocalDateTime periodoInicio) {
        this.periodoInicio = periodoInicio;
    }

    public LocalDateTime getPeriodoFin() {
        return periodoFin;
    }

    public void setPeriodoFin(LocalDateTime periodoFin) {
        this.periodoFin = periodoFin;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
}
