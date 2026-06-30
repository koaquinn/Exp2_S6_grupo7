package com.hospital.signos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String exchange = "hospital.signos";

    private Map<String, Rango> umbrales = new LinkedHashMap<>();

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public Map<String, Rango> getUmbrales() {
        return umbrales;
    }

    public void setUmbrales(Map<String, Rango> umbrales) {
        this.umbrales = umbrales;
    }

    public static class Rango {
        private double min;
        private double max;
        private String unidad;

        public double getMin() {
            return min;
        }

        public void setMin(double min) {
            this.min = min;
        }

        public double getMax() {
            return max;
        }

        public void setMax(double max) {
            this.max = max;
        }

        public String getUnidad() {
            return unidad;
        }

        public void setUnidad(String unidad) {
            this.unidad = unidad;
        }
    }
}
